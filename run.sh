#!/bin/bash

# Sustainability Intelligence Platform - Run Script
# This script starts both the backend and frontend services locally

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}Sustainability Intelligence Platform${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""

# Check if backend is already running
if lsof -Pi :8080 -sTCP:LISTEN -t >/dev/null 2>&1 ; then
    echo -e "${YELLOW}Warning: Port 8080 is already in use. Backend might already be running.${NC}"
    read -p "Kill existing process on port 8080? (y/n) " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        echo -e "${YELLOW}Killing process on port 8080...${NC}"
        kill $(lsof -t -i:8080) 2>/dev/null || true
        sleep 2
    fi
fi

# Check if frontend is already running
if lsof -Pi :4200 -sTCP:LISTEN -t >/dev/null 2>&1 ; then
    echo -e "${YELLOW}Warning: Port 4200 is already in use. Frontend might already be running.${NC}"
    read -p "Kill existing process on port 4200? (y/n) " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        echo -e "${YELLOW}Killing process on port 4200...${NC}"
        kill $(lsof -t -i:4200) 2>/dev/null || true
        sleep 2
    fi
fi

# Create logs directory
mkdir -p logs

echo -e "${GREEN}Step 1: Starting Backend (Spring Boot)${NC}"
echo -e "Building and starting Spring Boot application on port 8080..."
cd backend

# Check if Maven wrapper is executable
if [ ! -x "./mvnw" ]; then
    chmod +x ./mvnw
fi

# Start backend in background
./mvnw spring-boot:run > ../logs/backend.log 2>&1 &
BACKEND_PID=$!
echo -e "${GREEN}✓ Backend started with PID: $BACKEND_PID${NC}"
echo "  Backend logs: logs/backend.log"
cd ..

# Wait for backend to be ready
echo -e "${YELLOW}Waiting for backend to be ready...${NC}"
for i in {1..30}; do
    if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
        echo -e "${GREEN}✓ Backend is ready!${NC}"
        break
    fi
    if [ $i -eq 30 ]; then
        echo -e "${RED}✗ Backend failed to start within 30 seconds${NC}"
        echo -e "${YELLOW}Check logs/backend.log for details${NC}"
        exit 1
    fi
    sleep 1
    echo -n "."
done
echo ""

echo -e "${GREEN}Step 2: Starting Frontend (Angular)${NC}"
echo -e "Installing dependencies and starting Angular dev server on port 4200..."
cd frontend

# Check if node_modules exists
if [ ! -d "node_modules" ]; then
    echo -e "${YELLOW}Installing npm dependencies...${NC}"
    npm install
fi

# Start frontend in background
npm start > ../logs/frontend.log 2>&1 &
FRONTEND_PID=$!
echo -e "${GREEN}✓ Frontend started with PID: $FRONTEND_PID${NC}"
echo "  Frontend logs: logs/frontend.log"
cd ..

# Wait for frontend to be ready
echo -e "${YELLOW}Waiting for frontend to be ready...${NC}"
for i in {1..60}; do
    if curl -s http://localhost:4200 > /dev/null 2>&1; then
        echo -e "${GREEN}✓ Frontend is ready!${NC}"
        break
    fi
    if [ $i -eq 60 ]; then
        echo -e "${RED}✗ Frontend failed to start within 60 seconds${NC}"
        echo -e "${YELLOW}Check logs/frontend.log for details${NC}"
        exit 1
    fi
    sleep 1
    echo -n "."
done
echo ""

# Save PIDs to file for cleanup
echo "$BACKEND_PID" > .backend.pid
echo "$FRONTEND_PID" > .frontend.pid

echo ""
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}✓ All services are running!${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""
echo -e "Frontend:  ${GREEN}http://localhost:4200${NC}"
echo -e "Backend:   ${GREEN}http://localhost:8080${NC}"
echo -e "API Docs:  ${GREEN}http://localhost:8080/swagger-ui/index.html${NC}"
echo -e "Health:    ${GREEN}http://localhost:8080/actuator/health${NC}"
echo ""
echo -e "Logs:"
echo -e "  Backend:  logs/backend.log"
echo -e "  Frontend: logs/frontend.log"
echo ""
echo -e "${YELLOW}Press Ctrl+C to stop all services${NC}"
echo ""

# Trap SIGINT and SIGTERM to cleanup
cleanup() {
    echo ""
    echo -e "${YELLOW}Shutting down services...${NC}"
    
    if [ -f .backend.pid ]; then
        BACKEND_PID=$(cat .backend.pid)
        echo -e "Stopping backend (PID: $BACKEND_PID)..."
        kill $BACKEND_PID 2>/dev/null || true
        rm .backend.pid
    fi
    
    if [ -f .frontend.pid ]; then
        FRONTEND_PID=$(cat .frontend.pid)
        echo -e "Stopping frontend (PID: $FRONTEND_PID)..."
        kill $FRONTEND_PID 2>/dev/null || true
        rm .frontend.pid
    fi
    
    # Kill any remaining processes on ports
    lsof -t -i:8080 | xargs kill -9 2>/dev/null || true
    lsof -t -i:4200 | xargs kill -9 2>/dev/null || true
    
    echo -e "${GREEN}All services stopped.${NC}"
    exit 0
}

trap cleanup SIGINT SIGTERM

# Follow logs
echo -e "${YELLOW}Following backend logs (Ctrl+C to stop):${NC}"
tail -f logs/backend.log

