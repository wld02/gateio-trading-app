package com.gateio.trading.ui;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.gateio.trading.R;
import com.gateio.trading.api.GateIoApiClient;
import com.gateio.trading.security.InputValidator;
import com.gateio.trading.security.SecurityManager;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 合约交易界面
 * 支持永续合约的买入/卖出
 */
public class FuturesActivity extends AppCompatActivity {

    private GateIoApiClient apiClient;
    private Spinner spinnerContract;
    private Spinner spinnerSide;
    private Spinner spinnerLeverage;
    private Spinner spinnerOrderType;
    private EditText etPrice;
    private EditText etSize;
    private TextView tvAvailable;
    private TextView tvMarkPrice;
    private TextView tvPosition;
    private TextView tvFunding;
    private TextView tvResult;
    private ProgressBar progressBar;
    private String selectedContract = "BTC_USDT";
    private String currentMarkPrice = "0";

    // 常用合约列表
    private String[] contracts = {
            "BTC_USDT", "ETH_USDT", "BCH_USDT", "BSV_USDT", "XRP_USDT",
            "EOS_USDT", "LTC_USDT", "ADA_USDT", "TRX_USDT", "LINK_USDT",
            "DOT_USDT", "UNI_USDT", "SOL_USDT", "AAVE_USDT", "AVAX_USDT"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_futures);

        initApiClient();
        initViews();
        setupSpinners();
        setupListeners();
        loadData();
    }

    private void initApiClient() {
        SecurityManager securityManager = new SecurityManager(this);
        String apiKey = securityManager.getApiKey();
        String secretKey = securityManager.getSecretKey();

        if (apiKey.isEmpty() || secretKey.isEmpty()) {
            Toast.makeText(this, "请先配置API密钥", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        apiClient = new GateIoApiClient(apiKey, secretKey);
    }

    private void initViews() {
        spinnerContract = findViewById(R.id.spinnerContract);
        spinnerSide = findViewById(R.id.spinnerSide);
        spinnerLeverage = findViewById(R.id.spinnerLeverage);
        spinnerOrderType = findViewById(R.id.spinnerOrderType);
        etPrice = findViewById(R.id.etPrice);
        etSize = findViewById(R.id.etSize);
        tvAvailable = findViewById(R.id.tvAvailable);
        tvMarkPrice = findViewById(R.id.tvMarkPrice);
        tvPosition = findViewById(R.id.tvPosition);
        tvFunding = findViewById(R.id.tvFunding);
        tvResult = findViewById(R.id.tvResult);
        progressBar = findViewById(R.id.progressBar);

        // 设置默认杠杆
        ArrayAdapter<String> leverageAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"1x", "2x", "3x", "5x", "10x", "20x", "50x", "100x"});
        spinnerLeverage.setAdapter(leverageAdapter);
        spinnerLeverage.setSelection(4); // 默认10x
    }

    private void setupSpinners() {
        // 合约选择器
        ArrayAdapter<String> contractAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, contracts);
        spinnerContract.setAdapter(contractAdapter);
        spinnerContract.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedContract = contracts[position];
                loadFuturesData();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // 买卖方向选择器
        ArrayAdapter<String> sideAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"做多 (买入)", "做空 (卖出)"});
        spinnerSide.setAdapter(sideAdapter);

        // 订单类型选择器
        ArrayAdapter<String> orderTypeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"限价单", "市价单"});
        spinnerOrderType.setAdapter(orderTypeAdapter);
        spinnerOrderType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // 市价单不需要输入价格
                etPrice.setEnabled(position == 0);
                if (position == 1) {
                    etPrice.setText("市价");
                } else {
                    etPrice.setText("");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupListeners() {
        Button btnOpenPosition = findViewById(R.id.btnOpenPosition);
        Button btnClosePosition = findViewById(R.id.btnClosePosition);
        Button btnRefresh = findViewById(R.id.btnRefresh);

        btnOpenPosition.setOnClickListener(v -> openPosition());
        btnClosePosition.setOnClickListener(v -> closePosition());
        btnRefresh.setOnClickListener(v -> loadData());
    }

    private void loadData() {
        new LoadDataTask().execute();
    }

    private void loadFuturesData() {
        new LoadFuturesDataTask().execute();
    }

    private void openPosition() {
        // 验证输入
        String sizeStr = etSize.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        int orderTypePos = spinnerOrderType.getSelectedItemPosition();
        int sidePos = spinnerSide.getSelectedItemPosition();

        if (sizeStr.isEmpty()) {
            Toast.makeText(this, "请输入数量", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!InputValidator.isValidFuturesSize(sizeStr)) {
            Toast.makeText(this, "数量格式错误", Toast.LENGTH_SHORT).show();
            return;
        }

        // 价格验证（限价单必须填写价格）
        if (orderTypePos == 0 && (priceStr.isEmpty() || priceStr.equals("市价"))) {
            Toast.makeText(this, "请输入价格", Toast.LENGTH_SHORT).show();
            return;
        }

        if (orderTypePos == 0 && !InputValidator.isValidFuturesPrice(priceStr)) {
            Toast.makeText(this, "价格格式错误", Toast.LENGTH_SHORT).show();
            return;
        }

        // 确定买卖方向和数量
        String side = sidePos == 0 ? "buy" : "sell";
        int size = (int) Double.parseDouble(sizeStr);
        // 做多用正数，做空用负数
        if (sidePos == 1) {
            size = -size;
        }

        new PlaceOrderTask().execute(side, priceStr, String.valueOf(size), orderTypePos == 1 ? "market" : "limit");
    }

    private void closePosition() {
        String sizeStr = etSize.getText().toString().trim();

        if (sizeStr.isEmpty()) {
            Toast.makeText(this, "请输入平仓数量", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!InputValidator.isValidFuturesSize(sizeStr)) {
            Toast.makeText(this, "数量格式错误", Toast.LENGTH_SHORT).show();
            return;
        }

        int sidePos = spinnerSide.getSelectedItemPosition();
        // 平仓时方向相反
        String side = sidePos == 0 ? "sell" : "buy";
        int size = (int) Double.parseDouble(sizeStr);
        // 平多(卖出)用负数，平空(买入)用正数
        if (sidePos == 0) {
            size = -size;
        }

        new PlaceOrderTask().execute(side, "0", String.valueOf(size), "market");
    }

    /**
     * 加载合约数据任务
     */
    private class LoadDataTask extends AsyncTask<Void, Void, String> {

        @Override
        protected void onPreExecute() {
            progressBar.setVisibility(View.VISIBLE);
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                // 获取合约账户信息
                String accountResult = apiClient.getFuturesAccount();
                // 获取合约持仓
                String positionResult = apiClient.getFuturesPositions();
                // 获取合约行情
                String tickerResult = apiClient.getFuturesTickers(selectedContract);

                return accountResult + "|||" + positionResult + "|||" + tickerResult;
            } catch (Exception e) {
                e.printStackTrace();
                return "error:" + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            progressBar.setVisibility(View.GONE);

            if (result.startsWith("error:")) {
                tvResult.setText("加载失败: " + result.substring(6));
                return;
            }

            try {
                String[] parts = result.split("\\|\\|\\|");

                // 解析账户余额
                if (parts[0] != null && !parts[0].isEmpty()) {
                    JSONArray accountArray = new JSONArray(parts[0]);
                    if (accountArray.length() > 0) {
                        JSONObject account = accountArray.getJSONObject(0);
                        String available = account.optString("available", "0");
                        String orderMargin = account.optString("order_margin", "0");
                        tvAvailable.setText("可用: " + available + " USDT\n委托保证金: " + orderMargin + " USDT");
                    }
                }

                // 解析持仓
                if (parts.length > 1 && parts[1] != null && !parts[1].isEmpty()) {
                    JSONArray positionArray = new JSONArray(parts[1]);
                    StringBuilder positionText = new StringBuilder("当前持仓:\n");
                    boolean hasPosition = false;

                    for (int i = 0; i < positionArray.length(); i++) {
                        JSONObject position = positionArray.getJSONObject(i);
                        String contract = position.optString("contract", "");
                        if (contract.equals(selectedContract)) {
                            hasPosition = true;
                            String size = position.optString("size", "0");
                            String entryPrice = position.optString("entry_price", "0");
                            String pnl = position.optString("unrealised_pnl", "0");
                            String roe = position.optString("roe", "0");

                            positionText.append(contract)
                                    .append("\n数量: ").append(size)
                                    .append("\n开仓价: ").append(entryPrice)
                                    .append("\n盈亏: ").append(pnl)
                                    .append(" (ROE: ").append(roe).append("%)");
                        }
                    }

                    if (!hasPosition) {
                        positionText.append("无持仓");
                    }
                    tvPosition.setText(positionText.toString());
                }

                // 解析行情
                if (parts.length > 2 && parts[2] != null && !parts[2].isEmpty()) {
                    JSONArray tickerArray = new JSONArray(parts[2]);
                    if (tickerArray.length() > 0) {
                        JSONObject ticker = tickerArray.getJSONObject(0);
                        currentMarkPrice = ticker.optString("last", "0");
                        String fundingRate = ticker.optString("funding_rate", "0");
                        String high24h = ticker.optString("high_24h", "0");
                        String low24h = ticker.optString("low_24h", "0");

                        tvMarkPrice.setText("标记价格: $" + currentMarkPrice +
                                "\n资金费率: " + fundingRate +
                                "\n24h最高: $" + high24h +
                                "\n24h最低: $" + low24h);

                        // 如果价格为空，设为当前标记价格
                        if (etPrice.getText().toString().trim().isEmpty() ||
                                etPrice.getText().toString().trim().equals("市价")) {
                            etPrice.setText(currentMarkPrice);
                        }
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
                tvResult.setText("解析数据失败");
            }
        }
    }

    /**
     * 加载单个合约数据任务
     */
    private class LoadFuturesDataTask extends AsyncTask<Void, Void, String> {

        @Override
        protected String doInBackground(Void... voids) {
            try {
                String tickerResult = apiClient.getFuturesTickers(selectedContract);
                String fundingResult = apiClient.getFuturesFundingHistory(selectedContract, 1);
                return tickerResult + "|||" + fundingResult;
            } catch (Exception e) {
                e.printStackTrace();
                return "error:" + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result.startsWith("error:")) {
                return;
            }

            try {
                String[] parts = result.split("\\|\\|\\|");

                // 解析行情
                if (parts.length > 0 && parts[0] != null && !parts[0].isEmpty()) {
                    JSONArray tickerArray = new JSONArray(parts[0]);
                    if (tickerArray.length() > 0) {
                        JSONObject ticker = tickerArray.getJSONObject(0);
                        currentMarkPrice = ticker.optString("last", "0");
                        tvMarkPrice.setText("标记价格: $" + currentMarkPrice);
                    }
                }

                // 解析资金费用
                if (parts.length > 1 && parts[1] != null && !parts[1].isEmpty()) {
                    JSONArray fundingArray = new JSONArray(parts[1]);
                    if (fundingArray.length() > 0) {
                        JSONObject funding = fundingArray.getJSONObject(0);
                        String rate = funding.optString("rate", "0");
                        tvFunding.setText("下次资金费率: " + rate);
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 下单任务
     */
    private class PlaceOrderTask extends AsyncTask<String, Void, String> {

        private String orderSide;
        private int orderType;

        @Override
        protected void onPreExecute() {
            progressBar.setVisibility(View.VISIBLE);
            tvResult.setText("下单中...");
        }

        @Override
        protected String doInBackground(String... params) {
            try {
                orderSide = params[0];
                String price = params[1];
                String size = params[2];
                orderType = params[3].equals("market") ? 1 : 0;

                // 设置杠杆
                int leveragePos = spinnerLeverage.getSelectedItemPosition();
                int leverage = 10;
                switch (leveragePos) {
                    case 0: leverage = 1; break;
                    case 1: leverage = 2; break;
                    case 2: leverage = 3; break;
                    case 3: leverage = 5; break;
                    case 4: leverage = 10; break;
                    case 5: leverage = 20; break;
                    case 6: leverage = 50; break;
                    case 7: leverage = 100; break;
                }
                apiClient.setFuturesLeverage(selectedContract, leverage);

                // 下单
                String result;
                if (orderType == 1) {
                    // 市价单
                    result = apiClient.createFuturesMarketOrder(
                            selectedContract, orderSide, size, "cross_margin", false);
                } else {
                    // 限价单
                    result = apiClient.createFuturesOrder(
                            selectedContract, orderSide, price, size, "cross_margin", "limit", false);
                }

                return result;
            } catch (Exception e) {
                e.printStackTrace();
                return "error:" + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            progressBar.setVisibility(View.GONE);

            try {
                if (result.startsWith("error:")) {
                    tvResult.setText("下单失败: " + result.substring(6));
                    Toast.makeText(FuturesActivity.this, "下单失败", Toast.LENGTH_SHORT).show();
                    return;
                }

                JSONObject orderResult = new JSONObject(result);
                String orderId = orderResult.optString("id", "未知");
                String status = orderResult.optString("status", "unknown");
                String filledAmount = orderResult.optString("filled_amount", "0");
                String size = orderResult.optString("size", "0");

                String actionText = orderSide.equals("buy") ? "开多" : "开空";
                String resultText = "订单已提交!\n" +
                        "订单ID: " + orderId + "\n" +
                        "操作: " + actionText + "\n" +
                        "数量: " + size + "\n" +
                        "状态: " + status + "\n" +
                        "已成交: " + filledAmount;

                tvResult.setText(resultText);
                Toast.makeText(FuturesActivity.this, "下单成功", Toast.LENGTH_SHORT).show();

                // 清空输入
                etSize.setText("");

                // 刷新数据
                loadData();

            } catch (Exception e) {
                e.printStackTrace();
                tvResult.setText("解析结果失败: " + result);
            }
        }
    }
}
