@echo off
setlocal

if not exist bin (
    echo Compiled classes not found. Running compilation first...
    call compile.bat
    if errorlevel 1 exit /b 1
)

java -cp "bin;lib\sqlite-jdbc-3.46.1.3.jar" PersonalFinanceTrackerApp
