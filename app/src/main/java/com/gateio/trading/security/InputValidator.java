package com.gateio.trading.security;

import android.widget.EditText;
import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * 输入验证器
 * 验证用户输入的合法性，防止注入攻击和异常输入
 */
public class InputValidator {
    
    // 交易对格式: 大写字母+下划线+大写字母
    private static final Pattern CURRENCY_PAIR_PATTERN = Pattern.compile("^[A-Z]{2,10}_[A-Z]{2,10}$");
    
    // 价格格式: 正数，最多8位小数
    private static final Pattern PRICE_PATTERN = Pattern.compile("^\\d+(\\.\\d{1,8})?$");
    
    // 数量格式: 正数，最多8位小数
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("^\\d+(\\.\\d{1,8})?$");
    
    /**
     * 验证交易对格式
     */
    public static boolean validateCurrencyPair(String currencyPair) {
        if (currencyPair == null || currencyPair.isEmpty()) {
            return false;
        }
        return CURRENCY_PAIR_PATTERN.matcher(currencyPair).matches();
    }
    
    /**
     * 验证价格
     */
    public static boolean validatePrice(String price) {
        if (price == null || price.isEmpty()) {
            return false;
        }
        if (!PRICE_PATTERN.matcher(price).matches()) {
            return false;
        }
        try {
            BigDecimal priceValue = new BigDecimal(price);
            return priceValue.compareTo(BigDecimal.ZERO) > 0;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 验证数量
     */
    public static boolean validateAmount(String amount) {
        if (amount == null || amount.isEmpty()) {
            return false;
        }
        if (!AMOUNT_PATTERN.matcher(amount).matches()) {
            return false;
        }
        try {
            BigDecimal amountValue = new BigDecimal(amount);
            return amountValue.compareTo(BigDecimal.ZERO) > 0;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 验证交易总额
     */
    public static boolean validateTotal(String price, String amount) {
        if (!validatePrice(price) || !validateAmount(amount)) {
            return false;
        }
        try {
            BigDecimal priceValue = new BigDecimal(price);
            BigDecimal amountValue = new BigDecimal(amount);
            BigDecimal total = priceValue.multiply(amountValue);
            // 最小交易额 10 USDT
            return total.compareTo(new BigDecimal("10")) >= 0;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 清理输入，防止注入
     */
    public static String sanitizeInput(String input) {
        if (input == null) {
            return "";
        }
        // 移除可能导致问题的字符
        return input.replaceAll("[<>\"'%;()&+]", "");
    }
    
    /**
     * 验证 EditText 输入
     */
    public static boolean validateEditText(EditText editText, String type) {
        String input = editText.getText().toString().trim();
        
        switch (type) {
            case "currency_pair":
                return validateCurrencyPair(input);
            case "price":
                return validatePrice(input);
            case "amount":
                return validateAmount(input);
            default:
                return !input.isEmpty();
        }
    }
    
    /**
     * 显示验证错误
     */
    public static void showValidationError(EditText editText, String errorMessage) {
        editText.setError(errorMessage);
        editText.requestFocus();
    }
    
    // ==================== 合约交易验证 ====================
    
    // 合约名称格式: 大写字母+下划线+USDT
    private static final Pattern FUTURES_CONTRACT_PATTERN = Pattern.compile("^[A-Z]{2,10}_USDT$");
    
    // 合约数量格式: 整数
    private static final Pattern FUTURES_SIZE_PATTERN = Pattern.compile("^\d+$");
    
    /**
     * 验证合约名称格式
     */
    public static boolean validateFuturesContract(String contract) {
        if (contract == null || contract.isEmpty()) {
            return false;
        }
        return FUTURES_CONTRACT_PATTERN.matcher(contract).matches();
    }
    
    /**
     * 验证合约价格
     */
    public static boolean isValidFuturesPrice(String price) {
        if (price == null || price.isEmpty()) {
            return false;
        }
        if (!PRICE_PATTERN.matcher(price).matches()) {
            return false;
        }
        try {
            BigDecimal priceValue = new BigDecimal(price);
            return priceValue.compareTo(BigDecimal.ZERO) > 0;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 验证合约数量 (必须为正整数)
     */
    public static boolean isValidFuturesSize(String size) {
        if (size == null || size.isEmpty()) {
            return false;
        }
        if (!FUTURES_SIZE_PATTERN.matcher(size).matches()) {
            return false;
        }
        try {
            int sizeValue = Integer.parseInt(size);
            return sizeValue > 0;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 验证杠杆倍数 (1-100)
     */
    public static boolean validateLeverage(int leverage) {
        return leverage >= 1 && leverage <= 100;
    }
    
    /**
     * 验证合约买卖方向
     */
    public static boolean validateFuturesSide(String side) {
        return "buy".equals(side) || "sell".equals(side);
    }
}
