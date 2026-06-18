# Gate.io 交易 Android APP

一个基于 Gate.io API 开发的 Android 交易平台 APP，支持现货交易、查看账户余额、订单管理等功能。

## 📱 功能特性

### ✅ 已实现功能

1. **API Key 配置**
   - 首次启动自动引导配置 API Key 和 Secret Key
   - 安全存储用户凭证

2. **账户管理**
   - 查看账户余额
   - 显示各币种可用余额

3. **市场行情**
   - 实时查看 BTC/USDT 等交易对行情
   - 显示最新价、24h涨跌幅、最高价、最低价

4. **交易功能**
   - 支持限价单和市价单
   - 买入/卖出操作
   - 自动计算交易总额
   - 实时显示当前市场价格

5. **订单管理**
   - 查看未完成订单
   - 查看已完成订单
   - 订单详情展示

## 🔧 技术栈

- **开发语言**: Java
- **最低 SDK**: Android 5.0 (API 21)
- **目标 SDK**: Android 13 (API 33)
- **核心依赖**:
  - OkHttp3 (网络请求)
  - Material Design Components (UI组件)
  - AndroidX (支持库)
  - JSON.org (JSON处理)

## 📋 前置准备

### 1. 获取 Gate.io API Key

1. 访问 [Gate.io 官网](https://www.gate.io/) 并登录
2. 进入 "账户管理" -> "API 管理"
3. 创建新的 API Key
4. 权限设置：
   - ✅ 现货交易
   - ✅ 查看账户余额
   - ✅ 查看订单
5. 记录 `API Key` 和 `Secret Key`

⚠️ **安全提示**: 
- 请勿向他人泄露您的 API Key 和 Secret Key
- 建议仅开启必要的权限
- 可以设置 IP 白名单增强安全性

### 2. 开发环境要求

- Android Studio Arctic Fox 或更高版本
- JDK 8 或更高版本
- Android SDK (API 33)
- Gradle 7.5 或更高版本

## 🚀 安装和使用

### 方法一：从源码编译（推荐）

1. **克隆或下载项目**

```bash
# 如果使用 Git
git clone <repository-url>
cd Gate.io-Trading-App
```

或者将项目文件夹 `Gate.io-Trading-App` 复制到你的工作目录。

2. **使用 Android Studio 打开项目**

- 启动 Android Studio
- 选择 "Open an Existing Project"
- 选择 `Gate.io-Trading-App` 文件夹
- 等待 Gradle 同步完成

3. **配置 Android SDK 路径**

编辑 `local.properties` 文件，设置你的 Android SDK 路径：

```properties
sdk.dir=C\:\\Users\\YourUsername\\AppData\\Local\\Android\\Sdk
```

4. **编译和运行**

- 连接 Android 设备或启动模拟器
- 点击 "Run" 按钮 (▶️)
- 选择目标设备
- 等待 APP 安装和启动

### 方法二：直接安装 APK

如果你想快速测试，可以：

1. 在 Android 设备上启用 "未知来源" 安装
2. 将编译好的 APK 文件传输到设备
3. 点击安装

## 📖 使用指南

### 第一步：配置 API Key

1. 首次启动 APP，会显示 API 配置界面
2. 输入你的 `API Key` 和 `Secret Key`
3. 点击 "保存并进入"
4. 配置会自动保存，下次启动无需重新输入

💡 **提示**: 如果需要修改 API Key，可以清除 APP 数据或卸载重装。

### 第二步：查看主界面

主界面显示：
- **账户余额**: 你的各币种余额（仅显示余额>0的币种）
- **市场行情**: BTC/USDT 的实时行情
- **功能按钮**: 
  - "开始交易" - 进入交易界面
  - "我的订单" - 查看订单列表
  - "刷新数据" - 手动刷新余额和行情

### 第三步：开始交易

1. 点击主界面的 "开始交易" 按钮
2. 交易界面操作：
   - **选择交易对**: 默认 BTC_USDT，可修改（如 ETH_USDT）
   - **买卖切换**: 点击 "买入" 或 "卖出" 按钮
   - **订单类型**: 选择 "限价单" 或 "市价单"
   - **输入价格**: 限价单需填写价格
   - **输入数量**: 填写交易数量
   - **查看总额**: 自动计算总金额
   - **提交订单**: 点击 "提交订单" 按钮

3. 订单提交成功后会有提示

### 第四步：管理订单

1. 点击主界面的 "我的订单" 按钮
2. 订单列表界面：
   - 点击 "未完成" 查看待成交订单
   - 点击 "已完成" 查看历史订单
   - 显示订单详情：ID、方向、价格、数量、状态、时间

## 📁 项目结构

```
Gate.io-Trading-App/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/gateio/trading/
│   │   │   │   ├── api/
│   │   │   │   │   └── GateIoApiClient.java  # API 客户端
│   │   │   │   └── ui/
│   │   │   │       ├── ApiConfigActivity.java  # API 配置
│   │   │   │       ├── MainActivity.java       # 主界面
│   │   │   │       ├── TradeActivity.java      # 交易界面
│   │   │   │       └── OrdersActivity.java    # 订单列表
│   │   │   ├── res/
│   │   │   │   ├── layout/
│   │   │   │   │   ├── activity_api_config.xml
│   │   │   │   │   ├── activity_main.xml
│   │   │   │   │   ├── activity_trade.xml
│   │   │   │   │   └── activity_orders.xml
│   │   │   │   ├── values/
│   │   │   │   │   ├── strings.xml
│   │   │   │   │   ├── colors.xml
│   │   │   │   │   └── styles.xml
│   │   │   │   └── drawable/
│   │   │   │       └── order_bg.xml
│   │   │   └── AndroidManifest.xml
│   │   └── build.gradle
│   └── build.gradle
├── build.gradle
├── settings.gradle
├── gradle.properties
├── local.properties
└── README.md
```

## 🔐 安全说明

1. **API Key 存储**: 
   - API Key 和 Secret Key 使用 Android SharedPreferences 本地存储
   - 仅保存在设备上，不会上传到服务器

2. **网络安全**:
   - 所有 API 请求使用 HTTPS 加密传输
   - 签名认证确保请求合法性

3. **建议**:
   - 不要在无 Root 的设备上使用
   - 定期更换 API Key
   - 开启 IP 白名单限制
   - 仅授予必要的 API 权限

## ⚠️ 风险提示

1. **交易风险**: 数字货币交易存在高风险，请谨慎操作
2. **API 权限**: 请勿授予提现权限给 API Key
3. **测试建议**: 建议先使用小额资金测试
4. **责任声明**: 本 APP 仅供学习交流使用，使用本 APP 产生的任何损失与本开发者无关

## 🐛 常见问题

### Q1: API 请求失败怎么办？

**A**: 检查以下几点：
- API Key 和 Secret Key 是否正确
- 网络连接是否正常
- API Key 权限是否开启
- 是否触发了 API 限流

### Q2: 如何修改 API Key？

**A**: 
- 方法一：清除 APP 数据（设置 -> 应用管理 -> Gate.io 交易 APP -> 清除数据）
- 方法二：卸载重装 APP

### Q3: 为什么看不到余额？

**A**: 
- 确认 API Key 有 "查看账户余额" 权限
- 检查网络连接
- 点击 "刷新数据" 重试

### Q4: 订单提交失败？

**A**: 
- 检查账户余额是否充足
- 确认交易对是否正确
- 限价单价格是否合理
- 检查 API Key 交易权限

## 📝 开发笔记

### API 签名机制

Gate.io API 使用 HMAC SHA512 签名认证：

```
签名字符串 = HTTP方法 + "\n" + 请求路径 + "\n" + 查询参数 + "\n" + 请求体 + "\n" + 时间戳
签名 = HMAC_SHA512(Secret Key, 签名字符串)
```

### 主要 API 端点

- 获取账户余额: `GET /api/v4/spot/accounts`
- 创建订单: `POST /api/v4/spot/orders`
- 查询订单: `GET /api/v4/spot/orders`
- 获取行情: `GET /api/v4/spot/tickers`

完整 API 文档: https://www.gate.io/docs/developers/apiv4

## 🔄 更新日志

### v1.0 (2026-06-18)
- ✅ 初始版本发布
- ✅ 实现 API Key 配置
- ✅ 实现账户余额查询
- ✅ 实现市场行情查看
- ✅ 实现买卖交易功能
- ✅ 实现订单管理

## 📄 开源协议

本项目仅供学习交流使用。

## 👨‍💻 作者

OpenClaw AI Assistant

## 🙏 致谢

- Gate.io 提供的 API 接口
- OkHttp 网络库
- Android 开源社区

## 📧 联系方式

如有问题或建议，欢迎反馈。

---

**⚠️ 免责声明**: 本 APP 是第三方开发工具，与 Gate.io 官方无关。使用本 APP 进行交易的任何风险由用户自行承担。
