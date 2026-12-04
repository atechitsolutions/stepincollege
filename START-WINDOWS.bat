@echo off
setlocal
where npm >nul 2>nul
if errorlevel 1 (echo Install Node.js 20+ first.& pause& exit /b 1)
where mvn >nul 2>nul
if errorlevel 1 (echo Install Maven 3.9+ first.& pause& exit /b 1)
start "STEP IN COLLEGE API" cmd /k "cd /d %~dp0backend && set SPRING_PROFILES_ACTIVE=local && mvn spring-boot:run"
cd /d "%~dp0frontend"
if not exist node_modules call npm install
if errorlevel 1 (echo Frontend dependency installation failed.& pause& exit /b 1)
call npm run dev -- --host 127.0.0.1
pause
