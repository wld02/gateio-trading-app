package com.gateio.trading.api;

import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Gate.io API 客户端
 * 文档: https://www.gate.io/docs/developers/apiv4
 */
public class GateIoApiClient {
    
    private static final String BASE_URL = "https://api.gateio.ws";
    private static final String API_VERSION = "v4";
    
    private String apiKey;
    private String secretKey;
    private OkHttpClient httpClient;
    
    public GateIoApiClient() {
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }
    
    public GateIoApiClient() {
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .hostnameVerifier((hostname, session) -> {
                    // 验证主机名
                    return hostname.equals("api.gateio.ws") || hostname.equals("gate.io");
                })
                .build();
    }
    
    public GateIoApiClient(String apiKey, String secretKey) {
        this();
        this.apiKey = apiKey;
        this.secretKey = secretKey;
    }
    
    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }
    
    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }
    
    /**
     * 生成签名
     */
    private String generateSignature(String method, String url, String queryString, String payload, long timestamp) {
        try {
            // 构造签名字符串
            String stringToSign = method + "\n" + url + "\n" + queryString + "\n" + payload + "\n" + timestamp;
            
            // HMAC SHA512 签名
            Mac mac = Mac.getInstance("HmacSHA512");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
            mac.init(secretKeySpec);
            
            byte[] signatureBytes = mac.doFinal(stringToSign.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(signatureBytes);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
    
    /**
     * 公共 API 请求（无需签名）
     */
    public String publicRequest(String endpoint, String method, Map<String, String> params) throws IOException {
        String url = BASE_URL + "/" + API_VERSION + endpoint;
        String queryString = buildQueryString(params);
        
        if (!queryString.isEmpty()) {
            url += "?" + queryString;
        }
        
        Request.Builder requestBuilder = new Request.Builder()
                .url(url)
                .header("Content-Type", "application/json");
        
        if (method.equals("POST") || method.equals("PUT") || method.equals("DELETE")) {
            RequestBody body = RequestBody.create("", MediaType.parse("application/json"));
            requestBuilder.method(method, body);
        } else {
            requestBuilder.get();
        }
        
        Request request = requestBuilder.build();
        Response response = httpClient.newCall(request).execute();
        
        if (response.body() != null) {
            return response.body().string();
        }
        return null;
    }
    
    /**
     * 私有 API 请求（需要签名）
     */
    public String privateRequest(String endpoint, String method, Map<String, String> params, String payload) throws IOException {
        if (apiKey == null || secretKey == null) {
            throw new IOException("API Key 和 Secret Key 未设置");
        }
        
        String url = "/" + API_VERSION + endpoint;
        String queryString = buildQueryString(params);
        long timestamp = System.currentTimeMillis() / 1000;
        
        if (payload == null) {
            payload = "";
        }
        
        // 生成签名
        String signature = generateSignature(method, url, queryString, payload, timestamp);
        
        // 构造完整 URL
        String fullUrl = BASE_URL + url;
        if (!queryString.isEmpty()) {
            fullUrl += "?" + queryString;
        }
        
        Request.Builder requestBuilder = new Request.Builder()
                .url(fullUrl)
                .header("Content-Type", "application/json")
                .header("KEY", apiKey)
                .header("SIGN", signature)
                .header("Timestamp", String.valueOf(timestamp));
        
        if (method.equals("POST") || method.equals("PUT")) {
            RequestBody body = RequestBody.create(payload, MediaType.parse("application/json"));
            requestBuilder.method(method, body);
        } else if (method.equals("DELETE")) {
            requestBuilder.delete();
        } else {
            requestBuilder.get();
        }
        
        Request request = requestBuilder.build();
        Response response = httpClient.newCall(request).execute();
        
        if (response.body() != null) {
            return response.body().string();
        }
        return null;
    }
    
    private String buildQueryString(Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return "";
        }
        
        StringBuilder queryString = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (queryString.length() > 0) {
                queryString.append("&");
            }
            queryString.append(entry.getKey()).append("=").append(entry.getValue());
        }
        return queryString.toString();
    }
    
    // ==================== 公共 API ====================
    
    /**
     * 获取所有交易对信息
     */
    public String getCurrencyPairs() throws IOException {
        return publicRequest("/spot/currency_pairs", "GET", null);
    }
    
    /**
     * 获取交易市场深度
     */
    public String getOrderBook(String currencyPair, int limit) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("currency_pair", currencyPair);
        params.put("limit", String.valueOf(limit));
        return publicRequest("/spot/order_book", "GET", params);
    }
    
    /**
     * 获取最新成交记录
     */
    public String getTrades(String currencyPair, int limit) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("currency_pair", currencyPair);
        params.put("limit", String.valueOf(limit));
        return publicRequest("/spot/trades", "GET", params);
    }
    
    /**
     * 获取 K 线数据
     */
    public String getCandlesticks(String currencyPair, String interval, int limit) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("currency_pair", currencyPair);
        params.put("interval", interval);
        params.put("limit", String.valueOf(limit));
        return publicRequest("/spot/candlesticks", "GET", params);
    }
    
    /**
     * 获取 Ticker 信息
     */
    public String getTickers(String currencyPair) throws IOException {
        Map<String, String> params = new HashMap<>();
        if (currencyPair != null && !currencyPair.isEmpty()) {
            params.put("currency_pair", currencyPair);
        }
        return publicRequest("/spot/tickers", "GET", params);
    }
    
    // ==================== 私有 API ====================
    
    /**
     * 获取账户余额
     */
    public String getAccountBalance() throws IOException {
        return privateRequest("/spot/accounts", "GET", null, null);
    }
    
    /**
     * 创建订单
     */
    public String createOrder(String currencyPair, String side, String amount, String price, String type) throws IOException {
        JSONObject order = new JSONObject();
        order.put("currency_pair", currencyPair);
        order.put("side", side);
        order.put("amount", amount);
        order.put("price", price);
        order.put("type", type); // "limit" 或 "market"
        
        return privateRequest("/spot/orders", "POST", null, order.toString());
    }
    
    /**
     * 取消订单
     */
    public String cancelOrder(String orderId, String currencyPair) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("currency_pair", currencyPair);
        
        String endpoint = "/spot/orders/" + orderId;
        return privateRequest(endpoint, "DELETE", params, null);
    }
    
    /**
     * 查询订单列表
     */
    public String getOrders(String currencyPair, String status, int limit) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("currency_pair", currencyPair);
        if (status != null) {
            params.put("status", status);
        }
        params.put("limit", String.valueOf(limit));
        
        return privateRequest("/spot/orders", "GET", params, null);
    }
    
    /**
     * 查询个人成交记录
     */
    public String getMyTrades(String currencyPair, int limit) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("currency_pair", currencyPair);
        params.put("limit", String.valueOf(limit));
        
        return privateRequest("/spot/my_trades", "GET", params, null);
    }
    
    // ==================== 合约交易 API (永续合约) ====================
    
    private static final String FUTURES_BASE_URL = "https://api.gateio.ws";
    private static final String FUTURES_API_VERSION = "api/v4";
    
    /**
     * 合约交易公共请求
     */
    public String futuresPublicRequest(String endpoint, String method, Map<String, String> params) throws IOException {
        String url = FUTURES_BASE_URL + "/" + FUTURES_API_VERSION + endpoint;
        String queryString = buildQueryString(params);
        
        if (!queryString.isEmpty()) {
            url += "?" + queryString;
        }
        
        Request.Builder requestBuilder = new Request.Builder()
                .url(url)
                .header("Content-Type", "application/json");
        
        if (method.equals("POST") || method.equals("PUT") || method.equals("DELETE")) {
            RequestBody body = RequestBody.create("", MediaType.parse("application/json"));
            requestBuilder.method(method, body);
        } else {
            requestBuilder.get();
        }
        
        Request request = requestBuilder.build();
        Response response = httpClient.newCall(request).execute();
        
        if (response.body() != null) {
            return response.body().string();
        }
        return null;
    }
    
    /**
     * 合约交易私有请求
     */
    public String futuresPrivateRequest(String endpoint, String method, Map<String, String> params, String payload) throws IOException {
        if (apiKey == null || secretKey == null) {
            throw new IOException("API Key 和 Secret Key 未设置");
        }
        
        String url = "/" + FUTURES_API_VERSION + endpoint;
        String queryString = buildQueryString(params);
        long timestamp = System.currentTimeMillis() / 1000;
        
        if (payload == null) {
            payload = "";
        }
        
        // 生成签名
        String signature = generateSignature(method, url, queryString, payload, timestamp);
        
        // 构造完整 URL
        String fullUrl = FUTURES_BASE_URL + url;
        if (!queryString.isEmpty()) {
            fullUrl += "?" + queryString;
        }
        
        Request.Builder requestBuilder = new Request.Builder()
                .url(fullUrl)
                .header("Content-Type", "application/json")
                .header("KEY", apiKey)
                .header("SIGN", signature)
                .header("Timestamp", String.valueOf(timestamp));
        
        if (method.equals("POST") || method.equals("PUT")) {
            RequestBody body = RequestBody.create(payload, MediaType.parse("application/json"));
            requestBuilder.method(method, body);
        } else if (method.equals("DELETE")) {
            requestBuilder.delete();
        } else {
            requestBuilder.get();
        }
        
        Request request = requestBuilder.build();
        Response response = httpClient.newCall(request).execute();
        
        if (response.body() != null) {
            return response.body().string();
        }
        return null;
    }
    
    /**
     * 获取合约列表 (USDT永续合约)
     */
    public String getFuturesContracts() throws IOException {
        return futuresPublicRequest("/futures/usdt/contracts", "GET", null);
    }
    
    /**
     * 获取合约详情
     */
    public String getFuturesContract(String contract) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("contract", contract);
        return futuresPublicRequest("/futures/usdt/contracts/" + contract, "GET", params);
    }
    
    /**
     * 获取合约订单簿
     */
    public String getFuturesOrderBook(String contract, int limit) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("contract", contract);
        params.put("limit", String.valueOf(limit));
        return futuresPublicRequest("/futures/usdt/order_book", "GET", params);
    }
    
    /**
     * 获取合约成交记录
     */
    public String getFuturesTrades(String contract, int limit) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("contract", contract);
        params.put("limit", String.valueOf(limit));
        return futuresPublicRequest("/futures/usdt/trades", "GET", params);
    }
    
    /**
     * 获取合约Ticker (行情)
     */
    public String getFuturesTickers(String contract) throws IOException {
        Map<String, String> params = new HashMap<>();
        if (contract != null && !contract.isEmpty()) {
            params.put("contract", contract);
        }
        return futuresPublicRequest("/futures/usdt/tickers", "GET", params);
    }
    
    /**
     * 获取合约资金费用历史
     */
    public String getFuturesFundingHistory(String contract, int limit) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("contract", contract);
        params.put("limit", String.valueOf(limit));
        return futuresPublicRequest("/futures/usdt/funding_history", "GET", params);
    }
    
    // ==================== 合约交易私有 API ====================
    
    /**
     * 获取合约账户
     */
    public String getFuturesAccount() throws IOException {
        return futuresPrivateRequest("/futures/usdt/accounts", "GET", null, null);
    }
    
    /**
     * 获取合约持仓列表
     */
    public String getFuturesPositions() throws IOException {
        return futuresPrivateRequest("/futures/usdt/positions", "GET", null, null);
    }
    
    /**
     * 获取单个合约持仓
     */
    public String getFuturesPosition(String contract) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("contract", contract);
        return futuresPrivateRequest("/futures/usdt/positions/" + contract, "GET", params, null);
    }
    
    /**
     * 合约下单
     * @param contract 合约名称，如 "BTC_USDT"
     * @param side "buy" 或 "sell"
     * @param price 价格 (0为市价)
     * @param size 数量 (正数为开多，负数为开空)
     * @param settleMode 结算模式 "usdt" 或 "inverse"
     * @param orderType 订单类型 "limit" 或 "market"
     * @param reduceOnly 是否只减仓
     */
    public String createFuturesOrder(String contract, String side, String price, String size, 
                                      String settleMode, String orderType, boolean reduceOnly) throws IOException {
        JSONObject order = new JSONObject();
        order.put("contract", contract);
        order.put("side", side);
        order.put("price", price);
        order.put("size", size);
        order.put("settle_mode", settleMode); // "cross_margin" 或 "isolated_margin"
        order.put("order_type", orderType); // 0: limit, 1: po, 2: io, 3: uv
        order.put("reduce_only", reduceOnly);
        order.put("tif", "gtc"); // GTC, IOC, FOK
        
        return futuresPrivateRequest("/futures/usdt/orders", "POST", null, order.toString());
    }
    
    /**
     * 合约市价下单
     */
    public String createFuturesMarketOrder(String contract, String side, String size, 
                                            String settleMode, boolean reduceOnly) throws IOException {
        JSONObject order = new JSONObject();
        order.put("contract", contract);
        order.put("side", side);
        order.put("size", size);
        order.put("settle_mode", settleMode);
        order.put("order_type", "market"); // 市价单
        order.put("reduce_only", reduceOnly);
        order.put("tif", "ioc"); // 市价单使用IOC
        
        return futuresPrivateRequest("/futures/usdt/orders", "POST", null, order.toString());
    }
    
    /**
     * 取消合约订单
     */
    public String cancelFuturesOrder(String orderId) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("order_id", orderId);
        params.put("settle_mode", "cross_margin");
        
        return futuresPrivateRequest("/futures/usdt/orders/" + orderId, "DELETE", params, null);
    }
    
    /**
     * 获取合约订单列表
     */
    public String getFuturesOrders(String contract, String status, int limit) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("contract", contract);
        if (status != null) {
            params.put("status", status);
        }
        params.put("limit", String.valueOf(limit));
        params.put("settle_mode", "cross_margin");
        
        return futuresPrivateRequest("/futures/usdt/orders", "GET", params, null);
    }
    
    /**
     * 获取合约订单详情
     */
    public String getFuturesOrderDetail(String orderId) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("order_id", orderId);
        params.put("settle_mode", "cross_margin");
        
        return futuresPrivateRequest("/futures/usdt/orders/" + orderId, "GET", params, null);
    }
    
    /**
     * 设置合约杠杆
     * @param contract 合约名称
     * @param leverage 杠杆倍数 (1-100)
     */
    public String setFuturesLeverage(String contract, int leverage) throws IOException {
        JSONObject body = new JSONObject();
        body.put("leverage", String.valueOf(leverage));
        body.put("cross_margin", true); // 全仓
        
        return futuresPrivateRequest("/futures/usdt/positions/" + contract + "/leverage", "POST", null, body.toString());
    }
    
    /**
     * 获取用户合约成交记录
     */
    public String getFuturesMyTrades(String contract, int limit) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("contract", contract);
        params.put("limit", String.valueOf(limit));
        params.put("settle_mode", "cross_margin");
        
        return futuresPrivateRequest("/futures/usdt/user_trades", "GET", params, null);
    }
}
