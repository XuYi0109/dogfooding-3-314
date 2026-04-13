@echo off
chcp 65001 > nul
echo 正在编译 Java 桌面应用程序...

if not exist "out" mkdir out

javac -encoding UTF-8 -d out -sourcepath src\main\java ^
    src\main\java\com\example\dogfooding\Application.java ^
    src\main\java\com\example\dogfooding\model\User.java ^
    src\main\java\com\example\dogfooding\model\Product.java ^
    src\main\java\com\example\dogfooding\service\DataStorageService.java ^
    src\main\java\com\example\dogfooding\ui\MainFrame.java ^
    src\main\java\com\example\dogfooding\util\Validator.java ^
    src\main\java\com\example\dogfooding\util\DateUtil.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo 编译成功！
    echo.
) else (
    echo.
    echo 编译失败！请检查错误信息。
    echo.
    pause
    exit /b 1
)
