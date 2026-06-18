package com.gateio.trading.ui;

import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.gateio.trading.R;
import com.gateio.trading.api.GateIoApiClient;
import com.gateio.trading.security.SecurityManager;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 订单列表界面
 * 显示用户的订单记录
 */
public class OrdersActivity extends AppCompatActivity {
    
    private GateIoApiClient apiClient;
    private LinearLayout ordersContainer;
    private TextView tvLoading;
    private boolean showOpenOrders = true;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);
        
        initApiClient();
        initViews();
        setupListeners();
        loadOrders();
    }
    
    private void initApiClient() {
        SecurityManager securityManager = new SecurityManager(this);
        String apiKey = securityManager.getApiKey();
        String secretKey = securityManager.getSecretKey();
        apiClient = new GateIoApiClient(apiKey, secretKey);
    }
    
    private void initViews() {
        ordersContainer = findViewById(R.id.ordersContainer);
        tvLoading = findViewById(R.id.tvLoading);
    }
    
    private void setupListeners() {
        findViewById(R.id.btnOpenOrders).setOnClickListener(v -> {
            showOpenOrders = true;
            loadOrders();
        });
        
        findViewById(R.id.btnClosedOrders).setOnClickListener(v -> {
            showOpenOrders = false;
            loadOrders();
        });
    }
    
    private void loadOrders() {
        tvLoading.setText("加载中...");
        new LoadOrdersTask().execute();
    }
    
    private class LoadOrdersTask extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {
            try {
                String status = showOpenOrders ? "open" : "finished";
                return apiClient.getOrders("BTC_USDT", status, 20);
            } catch (Exception e) {
                return "error:" + e.getMessage();
            }
        }
        
        @Override
        protected void onPostExecute(String result) {
            if (result.startsWith("error:")) {
                tvLoading.setText("加载失败: " + result.substring(6));
                Toast.makeText(OrdersActivity.this, "加载失败", Toast.LENGTH_SHORT).show();
                return;
            }
            
            try {
                JSONArray orders = new JSONArray(result);
                ordersContainer.removeAllViews();
                
                if (orders.length() == 0) {
                    TextView tvEmpty = new TextView(OrdersActivity.this);
                    tvEmpty.setText("暂无订单");
                    tvEmpty.setTextSize(16);
                    tvEmpty.setPadding(0, 32, 0, 0);
                    ordersContainer.addView(tvEmpty);
                    return;
                }
                
                for (int i = 0; i < orders.length(); i++) {
                    JSONObject order = orders.getJSONObject(i);
                    
                    TextView tvOrder = new TextView(OrdersActivity.this);
                    String orderInfo = String.format(
                            "订单ID: %s\n方向: %s\n价格: %s\n数量: %s\n状态: %s\n时间: %s\n",
                            order.getString("id"),
                            order.getString("side"),
                            order.getString("price"),
                            order.getString("amount"),
                            order.getString("status"),
                            order.getString("create_time")
                    );
                    tvOrder.setText(orderInfo);
                    tvOrder.setPadding(16, 16, 16, 16);
                    tvOrder.setBackgroundResource(R.drawable.order_bg);
                    tvOrder.setCompoundDrawablePadding(16);
                    
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );
                    params.setMargins(0, 0, 0, 16);
                    tvOrder.setLayoutParams(params);
                    
                    ordersContainer.addView(tvOrder);
                }
            } catch (Exception e) {
                tvLoading.setText("解析订单失败");
            }
        }
    }
}
