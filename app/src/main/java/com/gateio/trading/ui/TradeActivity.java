package com.gateio.trading.ui;

import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.gateio.trading.R;
import com.gateio.trading.api.GateIoApiClient;
import com.gateio.trading.security.InputValidator;
import com.gateio.trading.security.SecurityManager;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 交易界面
 * 支持买入和卖出操作
 */
public class TradeActivity extends AppCompatActivity {
    
    private GateIoApiClient apiClient;
    private boolean isBuy = true; // true: 买入, false: 卖出
    
    private EditText etCurrencyPair;
    private Button btnBuy;
    private Button btnSell;
    private Spinner spinnerOrderType;
    private EditText etPrice;
    private EditText etAmount;
    private TextView tvTotal;
    private Button btnSubmitOrder;
    private TextView tvCurrentPrice;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trade);
        
        initApiClient();
        initViews();
        setupListeners();
        loadCurrentPrice();
    }
    
    private void initApiClient() {
        SecurityManager securityManager = new SecurityManager(this);
        String apiKey = securityManager.getApiKey();
        String secretKey = securityManager.getSecretKey();
        apiClient = new GateIoApiClient(apiKey, secretKey);
    }
    
    private void initViews() {
        etCurrencyPair = findViewById(R.id.etCurrencyPair);
        btnBuy = findViewById(R.id.btnBuy);
        btnSell = findViewById(R.id.btnSell);
        spinnerOrderType = findViewById(R.id.spinnerOrderType);
        etPrice = findViewById(R.id.etPrice);
        etAmount = findViewById(R.id.etAmount);
        tvTotal = findViewById(R.id.tvTotal);
        btnSubmitOrder = findViewById(R.id.btnSubmitOrder);
        tvCurrentPrice = findViewById(R.id.tvCurrentPrice);
        
        // 设置订单类型选项
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.order_types, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerOrderType.setAdapter(adapter);
    }
    
    private void setupListeners() {
        btnBuy.setOnClickListener(v -> {
            isBuy = true;
            btnBuy.setBackgroundTintList(getResources().getColorStateList(R.color.green));
            btnSell.setBackgroundTintList(getResources().getColorStateList(R.color.gray));
        });
        
        btnSell.setOnClickListener(v -> {
            isBuy = false;
            btnSell.setBackgroundTintList(getResources().getColorStateList(R.color.red));
            btnBuy.setBackgroundTintList(getResources().getColorStateList(R.color.gray));
        });
        
        // 计算总金额
        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateTotal();
            }
            
            @Override
            public void afterTextChanged(android.text.Editable s) {}
        };
        
        etPrice.addTextChangedListener(textWatcher);
        etAmount.addTextChangedListener(textWatcher);
        
        btnSubmitOrder.setOnClickListener(v -> {
            submitOrder();
        });
    }
    
    private void calculateTotal() {
        try {
            String priceStr = etPrice.getText().toString();
            String amountStr = etAmount.getText().toString();
            
            if (!priceStr.isEmpty() && !amountStr.isEmpty()) {
                double price = Double.parseDouble(priceStr);
                double amount = Double.parseDouble(amountStr);
                double total = price * amount;
                tvTotal.setText(String.format("总金额: %.2f USDT", total));
            }
        } catch (Exception e) {
            // 忽略计算错误
        }
    }
    
    private void loadCurrentPrice() {
        new LoadPriceTask().execute();
    }
    
    private class LoadPriceTask extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {
            try {
                String currencyPair = etCurrencyPair.getText().toString().trim();
                return apiClient.getTickers(currencyPair);
            } catch (Exception e) {
                return "error:" + e.getMessage();
            }
        }
        
        @Override
        protected void onPostExecute(String result) {
            if (!result.startsWith("error:")) {
                try {
                    JSONArray array = new JSONArray(result);
                    if (array.length() > 0) {
                        JSONObject ticker = array.getJSONObject(0);
                        String lastPrice = ticker.getString("last");
                        tvCurrentPrice.setText("当前价格: $" + lastPrice);
                        if (etPrice.getText().toString().isEmpty()) {
                            etPrice.setText(lastPrice);
                        }
                    }
                } catch (Exception e) {
                    tvCurrentPrice.setText("获取价格失败");
                }
            }
        }
    }
    
    private void submitOrder() {
        String currencyPair = etCurrencyPair.getText().toString().trim();
        String price = etPrice.getText().toString().trim();
        String amount = etAmount.getText().toString().trim();
        String orderType = spinnerOrderType.getSelectedItem().toString();
        
        // 输入验证
        if (!InputValidator.validateCurrencyPair(currencyPair)) {
            InputValidator.showValidationError(etCurrencyPair, "交易对格式不正确（如: BTC_USDT）");
            return;
        }
        
        if (!InputValidator.validateAmount(amount)) {
            InputValidator.showValidationError(etAmount, "数量格式不正确");
            return;
        }
        
        if (orderType.equals("限价单")) {
            if (!InputValidator.validatePrice(price)) {
                InputValidator.showValidationError(etPrice, "价格格式不正确");
                return;
            }
            if (!InputValidator.validateTotal(price, amount)) {
                Toast.makeText(this, "交易总额过小（最低 10 USDT）", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        
        String side = isBuy ? "买入" : "卖出";
        String type = orderType.equals("限价单") ? "limit" : "market";
        
        // 显示确认对话框
        showOrderConfirmationDialog(currencyPair, side, amount, price, type);
    }
    
    /**
     * 显示订单确认对话框
     */
    private void showOrderConfirmationDialog(String currencyPair, String side, String amount, String price, String orderType) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("确认订单");
        
        String message = String.format(
                "交易对: %s\n方向: %s\n数量: %s\n价格: %s\n订单类型: %s\n\n确认提交订单？",
                currencyPair,
                side,
                amount,
                orderType.equals("market") ? "市价" : price,
                orderType.equals("limit") ? "限价单" : "市价单"
        );
        
        builder.setMessage(message);
        builder.setPositiveButton("确认", (dialog, which) -> {
            new SubmitOrderTask().execute(currencyPair, side.equals("买入") ? "buy" : "sell", amount, price, orderType);
        });
        builder.setNegativeButton("取消", null);
        
        builder.show();
    }
    
    private class SubmitOrderTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            try {
                String currencyPair = params[0];
                String side = params[1];
                String amount = params[2];
                String price = params[3];
                String type = params[4];
                
                return apiClient.createOrder(currencyPair, side, amount, price, type);
            } catch (Exception e) {
                return "error:" + e.getMessage();
            }
        }
        
        @Override
        protected void onPostExecute(String result) {
            if (result.startsWith("error:")) {
                Toast.makeText(TradeActivity.this, "订单失败: " + result.substring(6), Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(TradeActivity.this, "订单提交成功！", Toast.LENGTH_LONG).show();
                // 清空输入框
                etAmount.setText("");
                // 可以跳转到订单列表
            }
        }
    }
}
