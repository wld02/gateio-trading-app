@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo ===================================================
echo    Gate.io 交易 APP - 一键编译工具
echo    适用于 Windows 系统
echo ===================================================
echo.

REM 检查是否已安装 Android Studio
set ANDROID_STUDIO_PATH=
set ANDROID_HOME=

echo [1/6] 检查 Android 开发环境...
echo.

REM 尝试查找 Android Studio
if exist "%LOCALAPPDATA%\Android\Sdk" (
    set ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk
    echo ✅ 找到 Android SDK: !ANDROID_HOME!
) else (
    echo ❌ 未找到 Android SDK
    echo.
    echo 您需要先安装 Android Studio:
    echo 1. 访问: https://developer.android.com/studio
    echo 2. 下载并安装 Android Studio
    echo 3. 安装时选择 "Standard" 安装类型
    echo 4. 等待 SDK 下载完成
    echo 5. 重新运行此脚本
    echo.
    pause
    exit /b 1
)

REM 设置环境变量
set PATH=%ANDROID_HOME%\platform-tools;%ANDROID_HOME%\tools;%PATH%

echo.
echo [2/6] 检查项目文件...
echo.

if not exist "app\build.gradle" (
    echo ❌ 错误: 未找到项目文件
    echo 请确保在项目根目录下运行此脚本
    echo 当前目录: %CD%
    echo.
    pause
    exit /b 1
)

echo ✅ 项目文件检查通过
echo.

echo [3/6] 创建 local.properties 文件...
echo.

(
echo sdk.dir=%ANDROID_HOME:\=\\%
) > local.properties

echo ✅ 已创建 local.properties
echo.

echo [4/6] 检查 Gradle Wrapper...
echo.

if not exist "gradlew.bat" (
    echo ⚠️  未找到 gradlew.bat，正在创建...
    REM 这里应该下载或创建 gradle wrapper
    echo 请手动运行: gradle wrapper
    echo.
    pause
    exit /b 1
)

echo ✅ Gradle Wrapper 检查通过
echo.

echo [5/6] 开始编译 Debug APK...
echo.
echo 这可能需要 5-15 分钟，取决于您的网速和电脑性能
echo 请耐心等待...
echo.

call gradlew.bat assembleDebug --no-daemon

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 编译失败！
    echo.
    echo 可能的原因:
    echo 1. 网络连接问题（无法下载依赖）
    echo 2. Android SDK 组件未安装完整
    echo 3. 项目文件损坏
    echo.
    echo 解决方法:
    echo 1. 检查网络连接
    echo 2. 打开 Android Studio，安装缺失的 SDK 组件
    echo 3. 查看上面的错误日志
    echo.
    pause
    exit /b 1
)

echo.
echo [6/6] 编译成功！查找 APK 文件...
echo.

set APK_PATH=app\build\outputs\apk\debug\app-debug.apk

if not exist "%APK_PATH%" (
    echo ❌ 未找到 APK 文件
    echo 期望路径: %APK_PATH%
    echo.
    echo 请手动查找 APK 文件:
    dir /s /b app\build\outputs\apk\*.apk
    echo.
    pause
    exit /b 1
)

echo ===================================================
echo   ✅ 编译成功！APK 文件已生成
echo ===================================================
echo.
echo APK 文件位置:
echo %CD%\%APK_PATH%
echo.
echo 文件大小:
dir "%APK_PATH%" | find ".apk"
echo.
echo 下一步:
echo 1. 将 APK 文件传输到您的安卓手机
echo 2. 在手机上点击 APK 文件进行安装
echo 3. 如果提示"禁止安装未知来源应用"，请在设置中允许
echo 4. 安装完成后，打开 APP，输入您的 Gate.io API Key
echo 5. 开始交易！
echo.
echo 按任意键打开 APK 文件所在文件夹...
pause >nul

start "" "app\build\outputs\apk\debug"

echo.
echo 感谢使用！
echo.
pause
