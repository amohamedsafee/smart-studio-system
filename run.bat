@echo off
setlocal

echo ==================================================
echo   STUDIO 99 - Smart Studio System Launcher
echo ==================================================
echo.

REM --- Database & App Configuration ---
if "%DB_URL%"=="" set "DB_URL=jdbc:mysql://localhost:3306/smart_studio?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true"
if "%DB_USERNAME%"=="" set "DB_USERNAME=root"
if "%DB_PASSWORD%"=="" set "DB_PASSWORD="
if "%JWT_SECRET%"=="" set "JWT_SECRET=studio99-dev-secret-key-change-before-prod-32bytes"
if "%SEED_ADMIN_PASSWORD%"=="" set "SEED_ADMIN_PASSWORD=Admin99!ChangeMe"

REM --- Ensure MySQL is running on port 3306 ---
powershell -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 3306 -State Listen -ErrorAction SilentlyContinue) { exit 0 } else { exit 1 }"
if errorlevel 1 (
    if exist "C:\xampp\mysql\bin\mysqld.exe" (
        echo [0/2] Starting XAMPP MySQL on port 3306 ...
        start "STUDIO 99 - MySQL (3306)" /MIN "C:\xampp\mysql\bin\mysqld.exe" --defaults-file="C:\xampp\mysql\bin\my.ini" --standalone
        timeout /t 4 /nobreak >nul
    ) else (
        echo [WARN] MySQL is not running on port 3306. Please start MySQL first.
    )
)

REM --- Locate Maven ---
set "MVN_CMD=mvn"
where mvn >nul 2>nul
if errorlevel 1 (
    if exist "%USERPROFILE%\tools\apache-maven-3.9.9\bin\mvn.cmd" (
        set "MVN_CMD=%USERPROFILE%\tools\apache-maven-3.9.9\bin\mvn.cmd"
    ) else (
        echo [ERROR] Maven not found on PATH or in "%USERPROFILE%\tools\apache-maven-3.9.9\bin".
        pause
        exit /b 1
    )
)

REM --- Check Node / npm ---
where npm >nul 2>nul
if errorlevel 1 (
    echo [ERROR] npm not found on PATH. Please install Node.js.
    pause
    exit /b 1
)

echo [1/2] Starting Spring Boot Backend on http://localhost:8080 ...
start "STUDIO 99 - Backend (8080)" /D "%~dp0backend" cmd /k call "%MVN_CMD%" spring-boot:run

echo [2/2] Starting Vue 3 Frontend on http://localhost:5173 ...
start "STUDIO 99 - Frontend (5173)" /D "%~dp0frontend" cmd /k npm run dev

echo.
echo Both services are starting in separate windows:
echo   - Frontend : http://localhost:5173
echo   - Backend  : http://localhost:8080/api
echo   - Swagger  : http://localhost:8080/swagger-ui.html
echo   - Admin    : admin@smartstudio.local / %SEED_ADMIN_PASSWORD%
echo.
pause
