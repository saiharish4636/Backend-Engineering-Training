@echo off
setlocal
cd /d "%~dp0customer-transaction-app" || exit /b 1

rem Prefer the isolated Day02 JDK if present. Changes last only for this script.
for /d %%D in ("%USERPROFILE%\.jdks\day02\jdk-21*") do (
    if exist "%%D\bin\javac.exe" set "JAVA_HOME=%%D"
)
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"

rem A Maven Wrapper download can be reused when Maven is absent from PATH.
where mvn.cmd >nul 2>&1
if errorlevel 1 (
    for /d %%D in ("%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.10.2-bin\*") do (
        if exist "%%D\apache-maven-3.10.2\bin\mvn.cmd" set "PATH=%%D\apache-maven-3.10.2\bin;%PATH%"
    )
)
where mvn.cmd >nul 2>&1 || (
    echo Install Maven and add its bin directory to PATH. See Day02\README.md.
    exit /b 1
)
echo Building and testing Day02...
call mvn.cmd -q package
if errorlevel 1 exit /b 1
java -jar target\customer-transaction-app-1.0.0-SNAPSHOT.jar
exit /b %errorlevel%
