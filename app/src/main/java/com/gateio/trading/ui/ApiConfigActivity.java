package com.gateio.trading.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.gateio.trading.R;
import com.gateio.trading.security.SecurityManager;

/**
 * API 配置界面
 * 用户在此输入 API Key 和 Secret Key
 */
public class ApiConfigActivity extends AppCompatActivity {
    
    private EditText etApiKey;
    private EditText etSecretKey;
    private Button btnSave;
    
    private SharedPreferences sharedPreferences;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // 检查是否已经配置过 API
        SecurityManager securityManager = new SecurityManager(this);
        
        if (securityManager.hasCredentials()) {
            // 已经配置过，直接进入主界面
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }
        
        setContentView(R.layout.activity_api_config);
        
        initViews();
        setupListeners(securityManager);
    }
    
    private void initViews() {
        etApiKey = findViewById(R.id.etApiKey);
        etSecretKey = findViewById(R.id.etSecretKey);
        btnSave = findViewById(R.id.btnSave);
    }
    
    private void setupListeners(SecurityManager securityManager) {
        btnSave.setOnClickListener(v -> {
            String apiKey = etApiKey.getText().toString().trim();
            String secretKey = etSecretKey.getText().toString().trim();
            
            // 验证输入格式
            if (!SecurityManager.validateApiKeyFormat(apiKey)) {
                Toast.makeText(this, "API Key 格式不正确", Toast.LENGTH_SHORT).show();
                return;
            }
            
            if (!SecurityManager.validateSecretKeyFormat(secretKey)) {
                Toast.makeText(this, "Secret Key 格式不正确", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // 保存到加密存储
            boolean success = securityManager.saveApiCredentials(apiKey, secretKey);
            
            if (success) {
                Toast.makeText(this, "配置成功！", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                Toast.makeText(this, "保存失败，请重试", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
