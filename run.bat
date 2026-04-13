@echo off
chcp 65001 > nul
echo 正在启动 Java 桌面应用程序...
echo.

if not exist "out" (
    echo 错误：未找到编译输出目录，请先运行 build.bat 进行编译
    pause
    exit /b 1
)

java -cp out com.example.dogfooding.Application
