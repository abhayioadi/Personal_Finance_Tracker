@echo off
setlocal

if not exist bin mkdir bin

javac -cp "lib\sqlite-jdbc-3.46.1.3.jar" -d bin src\*.java
if errorlevel 1 (
    echo Compilation failed.
    exit /b 1
)

echo Compilation successful.
