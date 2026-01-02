@echo off
REM ============================================
REM Start All Services Script (Windows)
REM ============================================

echo ====================================
echo Starting Auth System Services
echo ====================================
echo.

REM Check if Java is installed
java -version > nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install JDK 17 or higher
    pause
    exit /b 1
)

REM Check if Maven is installed
mvn -version > nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo ERROR: Maven is not installed or not in PATH
    echo Please install Maven 3.8 or higher
    pause
    exit /b 1
)

echo [1/5] Starting Service Discovery (Eureka)...
start "Discovery Service" cmd /k "cd /d %~dp0discovery-service && mvn spring-boot:run -Dspring-boot.run.profiles=dev"

echo Waiting for Discovery Service to start...
timeout /t 15 /nobreak > nul

echo [2/5] Starting Auth Service...
start "Auth Service" cmd /k "cd /d %~dp0auth-service && mvn spring-boot:run -Dspring-boot.run.profiles=dev"

echo Waiting for Auth Service to start...
timeout /t 10 /nobreak > nul

echo [3/5] Starting Dashboard Service...
start "Dashboard Service" cmd /k "cd /d %~dp0dashboard-service && mvn spring-boot:run -Dspring-boot.run.profiles=dev"

echo Waiting for Dashboard Service to start...
timeout /t 10 /nobreak > nul

echo [4/5] Starting API Gateway...
start "API Gateway" cmd /k "cd /d %~dp0api-gateway && mvn spring-boot:run -Dspring-boot.run.profiles=dev"

echo Waiting for Gateway to start...
timeout /t 10 /nobreak > nul

echo [5/5] Starting Frontend...
start "Frontend" cmd /k "cd /d %~dp0frontend && npm install && npm run dev"

echo.
echo ====================================
echo All services started!
echo ====================================
echo.
echo Service URLs:
echo   - Discovery Service: http://localhost:8761
echo   - Auth Service: http://localhost:8081
echo   - Dashboard Service: http://localhost:8082
echo   - API Gateway: http://localhost:8080
echo   - Frontend: http://localhost:5173
echo.
echo Demo Accounts:
echo   - admin@app.com / admin123 (ADMIN)
echo   - student@app.com / student123 (STUDENT)
echo   - faculty@app.com / faculty123 (FACULTY)
echo.
pause
