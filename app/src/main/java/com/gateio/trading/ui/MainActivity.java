package com.gateio.trading.ui;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.gateio.trading.R;
import com.gateio.trading.api.GateIoApiClient;
import com.gateio.trading.security.SecurityManager;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 主界面
 * 显示账户余额和市场行情
 */
public class MainActivity extends AppCompatActivity {
    
    private GateIoApiClient apiClient;
    private TextView tvBalance;
    private TextView tvMarket;
    private Button btnTrade;
    private Button btnOrders;
    private Button btnFutures;
    private Button btnRefresh;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initApiClient();
        initViews();
        setupListeners();
        loadData();
    }
    
    private void initApiClient() {
        SecurityManager securityManager = new SecurityManager(this);
        String apiKey = securityManager.getApiKey();
        String secretKey = securityManager.getSecretKey();
        
        if (apiKey.isEmpty() || secretKey.isEmpty()) {
            // 未配置 API，返回配置界面
            startActivity(new Intent(this, ApiConfigActivity.class));
            finish();
            return;
        }
        
        apiClient = new GateIoApiClient(apiKey, secretKey);
    }
    
    private void initViews() {
        tvBalance = findViewById(R.id.tvBalance);
        tvMarket = findViewById(R.id.tvMarket);
        btnTrade = findViewById(R.id.btnTrade);
        btnOrders = findViewById(R.id.btnOrders);
        btnFutures = findViewById(R.id.btnFutures);
        btnRefresh = findViewById(R.id.btnRefresh);
    }
    
    private void setupListeners() {
        btnTrade.setOnClickListener(v -> {
            startActivity(new Intent(this, TradeActivity.class));
        });
        
        btnOrders.setOnClickListener(v -> {
            startActivity(new Intent(this, OrdersActivity.class));
        });
        
        btnFutures.setOnClickListener(v -> {
            startActivity(new Intent(this, FuturesActivity.class));
        });
        
        btnRefresh.setOnClickListener(v -> {
            loadData();
        });
    }
    
    private void loadData() {
        new LoadDataTask().execute();
    }
    
    private class LoadDataTask extends AsyncTask<Void, Void, String> {
        
        @Override
        protected String doInBackground(Void... voids) {
            try {
                // 获取账户余额
                String balanceResult = apiClient.getAccountBalance();
                
                // 获取市场行情 (BTC_USDT)
                String marketResult = apiClient.getTickers("BTC_USDT");
                
                return balanceResult + "|||" + marketResult;
            } catch (Exception e) {
                e.printStackTrace();
                return "error:" + e.getMessage();
            }
        }
        
        @Override
        protected void onPostExecute(String result) {
            if (result.startsWith("error:")) {
                Toast.makeText(MainActivity.this, "加载失败: " + result.substring(6), Toast.LENGTH_LONG).show();
                return;
            }
            
            String[] results = result.split("\\|\\|\\|");
            
            // 显示账户余额
            try {
                JSONArray balanceArray = new JSONArray(results[0]);
                StringBuilder balanceText = new StringBuilder();
                for (int i = 0; i < Math.min(balanceArray.length(), 5); i++) {
                    JSONObject balance = balanceArray.getJSONObject(i);
                    String currency = balance.getString("currency");
                    String available = balance.getString("available");
                    if (Double.parseDouble(available) > 0) {
                        balanceText.append(currency).append(": ").append(available).append("\n");
                    }
                }
                tvBalance.setText(balanceText.toString());
            } catch (Exception e) {
                tvBalance.setText("解析余额失败");
            }
            
            // 显示市场行情
            try {
                JSONArray marketArray = new JSONArray(results[1]);
                if (marketArray.length() > 0) {
                    JSONObject ticker = marketArray.getJSONObject(0);
                    String last = ticker.getString("last");
                    String changePercentage = ticker.getString("change_percentage");
                    String high24h = ticker.getString("high_24h");
                    String low24h = ticker.getString("low_24h");
                    
                    String marketText = "BTC/USDT\n" +
                            "最新价: $" + last + "\n" +
                            "24h涨跌: " + changePercentage + "%\n" +
                            "24h最高: $" + high24h + "\n" +
                            "24h最低: $" + low24h;
                    
                    tvMarket.setText(marketText);
                }
            } catch (Exception e) {
                tvMarket.setText("解析行情失败");
            }
        }
    }
}
