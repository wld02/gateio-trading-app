package com.gateio.trading.security;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * 安全管理器
 * 负责 API Key 的加密存储和安全管理
 */
public class SecurityManager {
    
    private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";
    private static final String KEY_ALIAS = "GateIoApiKey";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final String ENCRYPTED_PREFS_FILE = "encrypted_gateio_config";
    
    private Context context;
    private MasterKey masterKey;
    private SharedPreferences encryptedSharedPreferences;
    
    public SecurityManager(Context context) {
        this.context = context;
        initEncryption();
    }
    
    /**
     * 初始化加密系统
     */
    private void initEncryption() {
        try {
            // 创建或获取 MasterKey
            MasterKey.Builder masterKeyBuilder = new MasterKey.Builder(context, MasterKey.DEFAULT_MASTER_KEY_ALIAS);
            masterKeyBuilder.setKeyScheme(MasterKey.KeyScheme.AES256_GCM);
            masterKey = masterKeyBuilder.build();
            
            // 创建加密的 SharedPreferences
            encryptedSharedPreferences = EncryptedSharedPreferences.create(
                    context,
                    ENCRYPTED_PREFS_FILE,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * 安全保存 API 凭证
     */
    public boolean saveApiCredentials(String apiKey, String secretKey) {
        try {
            SharedPreferences.Editor editor = encryptedSharedPreferences.edit();
            editor.putString("encrypted_api_key", apiKey);
            editor.putString("encrypted_secret_key", secretKey);
            editor.putLong("save_timestamp", System.currentTimeMillis());
            editor.apply();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 安全读取 API Key
     */
    public String getApiKey() {
        try {
            return encryptedSharedPreferences.getString("encrypted_api_key", "");
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
    
    /**
     * 安全读取 Secret Key
     */
    public String getSecretKey() {
        try {
            return encryptedSharedPreferences.getString("encrypted_secret_key", "");
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
    
    /**
     * 清除所有敏感数据
     */
    public boolean clearCredentials() {
        try {
            SharedPreferences.Editor editor = encryptedSharedPreferences.edit();
            editor.clear();
            editor.apply();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 检查是否已配置 API
     */
    public boolean hasCredentials() {
        String apiKey = getApiKey();
        return apiKey != null && !apiKey.isEmpty();
    }
    
    /**
     * 验证 API 凭证格式
     */
    public static boolean validateApiKeyFormat(String apiKey) {
        return apiKey != null && apiKey.length() >= 20 && apiKey.matches("^[a-zA-Z0-9]+$");
    }
    
    /**
     * 验证 Secret Key 格式
     */
    public static boolean validateSecretKeyFormat(String secretKey) {
        return secretKey != null && secretKey.length() >= 30 && secretKey.matches("^[a-zA-Z0-9]+$");
    }
    
    /**
     * 生成请求签名时使用的随机数
     */
    public static String generateNonce() {
        return String.valueOf(System.currentTimeMillis() * 1000 + (int)(Math.random() * 1000));
    }
}
