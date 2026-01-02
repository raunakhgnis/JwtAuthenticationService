#!/bin/bash
# ============================================
# Start All Services Script (Linux/Mac)
# ============================================

echo "===================================="
echo "Starting Auth System Services"
echo "===================================="
echo ""

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "ERROR: Java is not installed"
    echo "Please install JDK 17 or higher"
    exit 1
fi

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "ERROR: Maven is not installed"
    echo "Please install Maven 3.8 or higher"
    exit 1
fi

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

echo "[1/5] Starting Service Discovery (Eureka)..."
cd "$SCRIPT_DIR/discovery-service"
mvn spring-boot:run -Dspring-boot.run.profiles=dev &
DISCOVERY_PID=$!

echo "Waiting for Discovery Service to start..."
sleep 15

echo "[2/5] Starting Auth Service..."
cd "$SCRIPT_DIR/auth-service"
mvn spring-boot:run -Dspring-boot.run.profiles=dev &
AUTH_PID=$!

echo "Waiting for Auth Service to start..."
sleep 10

echo "[3/5] Starting Dashboard Service..."
cd "$SCRIPT_DIR/dashboard-service"
mvn spring-boot:run -Dspring-boot.run.profiles=dev &
DASHBOARD_PID=$!

echo "Waiting for Dashboard Service to start..."
sleep 10

echo "[4/5] Starting API Gateway..."
cd "$SCRIPT_DIR/api-gateway"
mvn spring-boot:run -Dspring-boot.run.profiles=dev &
GATEWAY_PID=$!

echo "Waiting for Gateway to start..."
sleep 10

echo "[5/5] Starting Frontend..."
cd "$SCRIPT_DIR/frontend"
npm install && npm run dev &
FRONTEND_PID=$!

echo ""
echo "===================================="
echo "All services started!"
echo "===================================="
echo ""
echo "Service URLs:"
echo "  - Discovery Service: http://localhost:8761"
echo "  - Auth Service: http://localhost:8081"
echo "  - Dashboard Service: http://localhost:8082"
echo "  - API Gateway: http://localhost:8080"
echo "  - Frontend: http://localhost:5173"
echo ""
echo "Demo Accounts:"
echo "  - admin@app.com / admin123 (ADMIN)"
echo "  - student@app.com / student123 (STUDENT)"
echo "  - faculty@app.com / faculty123 (FACULTY)"
echo ""
echo "Process IDs:"
echo "  - Discovery: $DISCOVERY_PID"
echo "  - Auth: $AUTH_PID"
echo "  - Dashboard: $DASHBOARD_PID"
echo "  - Gateway: $GATEWAY_PID"
echo "  - Frontend: $FRONTEND_PID"
echo ""
echo "Press Ctrl+C to stop all services"

# Wait for user interrupt
trap "kill $DISCOVERY_PID $AUTH_PID $DASHBOARD_PID $GATEWAY_PID $FRONTEND_PID 2>/dev/null; exit" SIGINT SIGTERM
wait
