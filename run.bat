@echo off
cls

echo ==============================
echo  Hospital Management System
echo ==============================

:: Compile all Java files
javac -cp "lib/mysql-connector-j-9.4.0.jar;src" src/*.java

if %errorlevel% neq 0 (
    echo.
    echo Compilation failed! Please fix errors and try again.
    pause
    exit /b 1
)

echo Compilation successful!

:: Run the application
java -cp "lib/mysql-connector-j-9.4.0.jar;src" HospitalManagement

echo.
echo Application ended.
pause
