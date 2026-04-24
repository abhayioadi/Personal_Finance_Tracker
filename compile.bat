@echo off
setlocal

if not exist out mkdir out

javac -cp "lib\sqlite-jdbc-3.46.1.3.jar" -d out src\*.java
if errorlevel 1 (
    echo Compilation failed.
    exit /b 1
)

echo Compilation successful.
