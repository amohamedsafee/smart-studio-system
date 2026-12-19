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

REM --- 1. Start XAMPP MySQL if port 3306 is not listening ---
powershell -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 3306 -State Listen -ErrorAction SilentlyContinue) { exit 0 } else { exit 1 }"
if errorlevel 1 (
    if exist "C:\xampp\mysql\bin\mysqld.exe" (
        echo [1/3] Starting MySQL on port 3306 ...
        start "STUDIO 99 - MySQL" /MIN "C:\xampp\mysql\bin\mysqld.exe" --defaults-file="C:\xampp\mysql\bin\my.ini" --standalone
        timeout /t 4 /nobreak >nul
    ) else (
        echo [ERROR] MySQL is not running on port 3306 and C:\xampp\mysql\bin\mysqld.exe was not found.
        pause
        exit /b 1
    )
) else (
    echo [1/3] MySQL is already running on port 3306.
)

REM --- 2. Locate Maven ---
set "MVN_BIN="
where mvn >nul 2>nul
if not errorlevel 1 set "MVN_BIN=mvn"
if "%MVN_BIN%"=="" (
    if exist "%USERPROFILE%\tools\apache-maven-3.9.9\bin\mvn.cmd" (
        set "MVN_BIN=%USERPROFILE%\tools\apache-maven-3.9.9\bin\mvn.cmd"
    )
)
if "%MVN_BIN%"=="" (
    echo [ERROR] Maven not found on PATH or in %USERPROFILE%\tools\apache-maven-3.9.9\bin.
    pause
    exit /b 1
)

REM --- 3. Check Node / npm ---
where npm >nul 2>nul
if errorlevel 1 (
    echo [ERROR] npm not found on PATH. Please install Node.js.
    pause
    exit /b 1
)

REM --- 4. Start Backend (8080) ---
powershell -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue) { exit 0 } else { exit 1 }"
if errorlevel 1 (
    echo [2/3] Starting Spring Boot Backend on http://localhost:8080 ...
    start "STUDIO 99 - Backend" /D "%~dp0backend" cmd /k "%MVN_BIN% spring-boot:run"
) else (
    echo [2/3] Backend is already running on port 8080.
)

REM --- 5. Start Frontend (5173) ---
powershell -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 5173 -State Listen -ErrorAction SilentlyContinue) { exit 0 } else { exit 1 }"
if errorlevel 1 (
    echo [3/3] Starting Vue 3 Frontend on http://localhost:5173 ...
    start "STUDIO 99 - Frontend" /D "%~dp0frontend" cmd /k "npm run dev"
) else (
    echo [3/3] Frontend is already running on port 5173.
)

echo.
echo ==================================================
echo   Frontend : http://localhost:5173
echo   Backend  : http://localhost:8080/api
echo   Swagger  : http://localhost:8080/swagger-ui.html
echo   Admin    : admin@smartstudio.local / %SEED_ADMIN_PASSWORD%
echo ==================================================
echo.
timeout /t 3 /nobreak >nul
start "" "http://localhost:5173"
pause
