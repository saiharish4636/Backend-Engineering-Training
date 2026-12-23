@echo off
setlocal
set "MAVEN_VERSION=3.9.11"
set "MAVEN_HOME=%USERPROFILE%\.m2\employee-management-maven\apache-maven-%MAVEN_VERSION%"
set "MAVEN_BIN=%MAVEN_HOME%\bin\mvn.cmd"

if exist "%MAVEN_BIN%" goto runmaven

echo Maven %MAVEN_VERSION% is not cached. Downloading it now...
set "DOWNLOAD_DIR=%USERPROFILE%\.m2\employee-management-maven"
set "ZIP_FILE=%DOWNLOAD_DIR%\apache-maven-%MAVEN_VERSION%-bin.zip"

if not exist "%DOWNLOAD_DIR%" mkdir "%DOWNLOAD_DIR%"

powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "$ErrorActionPreference='Stop'; $u='https://archive.apache.org/dist/maven/maven-3/%MAVEN_VERSION%/binaries/apache-maven-%MAVEN_VERSION%-bin.zip'; Invoke-WebRequest -Uri $u -OutFile '%ZIP_FILE%'; Expand-Archive -LiteralPath '%ZIP_FILE%' -DestinationPath '%DOWNLOAD_DIR%' -Force"

if errorlevel 1 (
  echo Maven download failed. Check your internet connection and try again.
  exit /b 1
)

if not exist "%MAVEN_BIN%" (
  echo Maven files were not found after extraction.
  exit /b 1
)

:runmaven
call "%MAVEN_BIN%" %*
exit /b %ERRORLEVEL%
