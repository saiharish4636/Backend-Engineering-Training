@echo off
setlocal
cd /d "%~dp0" || exit /b 1
for /d %%D in ("%USERPROFILE%\.jdks\day02\jdk-21*") do (
    if exist "%%D\bin\java.exe" set "JAVA_HOME=%%D"
)
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
where java.exe >nul 2>&1 || (
    echo Java 21 is required. See Day02\README.md for setup.
    pause
    exit /b 1
)
java.exe -jar "Day02\customer-transaction-app\target\customer-transaction-app-1.0.0-SNAPSHOT.jar"
if errorlevel 1 (
    echo Check Java 21 is installed and the ZIP was fully extracted.
    pause
    exit /b 1
)
