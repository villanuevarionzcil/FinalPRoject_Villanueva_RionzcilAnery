@echo off
REM =====================================================
REM  Dormitory Management System - Build & Run Script
REM  Prerequisites:
REM    - JDK 17+ installed and in PATH
REM    - mysql-connector-j-9.x.jar placed in lib\
REM =====================================================

echo === Dormitory Management System ===
echo.

REM Check if lib folder has a jar
if not exist "lib\*.jar" (
    echo ERROR: No MySQL connector JAR found in lib\
    echo Please download mysql-connector-j from:
    echo   https://dev.mysql.com/downloads/connector/j/
    echo Place the .jar file in the lib\ folder.
    pause
    exit /b 1
)

REM Create output directory
if not exist "out" mkdir out

REM Get the connector jar name
for %%f in (lib\*.jar) do set CONNECTOR=%%f

echo [1] Compiling Java sources...
javac -cp ".;%CONNECTOR%" -d out -sourcepath src ^
    src\main\Main.java ^
    src\database\DBConnection.java ^
    src\models\RoomType.java ^
    src\models\Room.java ^
    src\models\Student.java ^
    src\models\Tenant.java ^
    src\models\Payment.java ^
    src\dao\CrudDAO.java ^
    src\dao\RoomTypeDAO.java ^
    src\dao\RoomDAO.java ^
    src\dao\StudentDAO.java ^
    src\dao\TenantDAO.java ^
    src\dao\PaymentDAO.java ^
    src\utils\Validator.java ^
    src\gui\MainDashboard.java ^
    src\gui\RoomTypePanel.java ^
    src\gui\RoomPanel.java ^
    src\gui\StudentPanel.java ^
    src\gui\TenantPanel.java ^
    src\gui\PaymentPanel.java

if %ERRORLEVEL% neq 0 (
    echo.
    echo COMPILATION FAILED. Check error messages above.
    pause
    exit /b 1
)

echo [2] Compilation successful!
echo [3] Launching application...
echo.

java -cp ".;out;%CONNECTOR%" main.Main

pause
