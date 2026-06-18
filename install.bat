@echo off
chcp 65001 >nul
echo ================================================
echo    Gate.io 交易 APP - 自动编译安装脚本
echo ================================================
echo.

REM 检查 Android SDK
set ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk
if not exist "%ANDROID_HOME%" (
    echo [错误] 未找到 Android SDK
    echo 请先安装 Android Studio
    echo 下载地址: https://developer.android.com/studio
    pause
    exit /b 1
)

echo [1/5] 检查 Android SDK... OK
echo.

REM 检查 ADB
set ADB=%ANDROID_HOME%\platform-tools\adb.exe
if not exist "%ADB%" (
    echo [错误] 未找到 ADB 工具
    pause
    exit /b 1
)

echo [2/5] 检查 ADB 工具... OK
echo.

REM 检查连接的设备
echo [3/5] 检查手机连接...
%ADB% devices

echo.
echo 请确保:
echo 1. 手机已通过 USB 连接到电脑
echo 2. 手机已开启开发者选项和 USB 调试
echo 3. 手机上已授权此电脑的 USB 调试权限
echo.
pause

REM 编译项目
echo [4/5] 开始编译项目...
echo 这可能需要 5-10 分钟，请耐心等待...
echo.

cd /d "%~dp0"
call gradlew.bat assembleDebug

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [错误] 编译失败！
    echo 请检查:
    echo 1. Android SDK 是否安装完整
    echo 2. local.properties 中的 SDK 路径是否正确
    echo 3. 网络连接是否正常（需要下载依赖）
    echo.
    pause
    exit /b 1
)

echo.
echo [5/5] 编译成功！开始安装到手机...
echo.

REM 安装 APK
set APK_PATH=app\build\outputs\apk\debug\app-debug.apk
if not exist "%APK_PATH%" (
    echo [错误] 未找到 APK 文件: %APK_PATH%
    pause
    exit /b 1
)

%ADB% install -r "%APK_PATH%"

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [错误] 安装失败！
    echo 请检查:
    echo 1. 手机是否已连接
    echo 2. 是否允许安装未知来源应用
    echo 3. 手机存储空间是否充足
    echo.
    pause
    exit /b 1
)

echo.
echo ================================================
echo   ✅ 安装成功！
echo ================================================
echo.
echo APP 已成功安装到你的手机！
echo.
echo 下一步:
echo 1. 在手机上找到 "Gate.io 交易 APP" 图标
echo 2. 点击启动 APP
echo 3. 输入你的 Gate.io API Key 和 Secret Key
echo 4. 开始交易！
echo.
echo ⚠️  安全提示:
echo - 请妥善保管你的 API Key
echo - 建议仅开启必要的 API 权限
echo - 不要开启提现权限
echo - 首次使用请先小额测试
echo.
pause
