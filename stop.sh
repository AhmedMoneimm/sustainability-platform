#!/bin/bash

# Sustainability Intelligence Platform - Stop Script
# This script stops all running services

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${YELLOW}Stopping Sustainability Intelligence Platform...${NC}"

# Stop processes by PID files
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

# Kill any remaining processes on the ports
echo -e "Checking for remaining processes on ports 8080 and 4200..."

if lsof -Pi :8080 -sTCP:LISTEN -t >/dev/null 2>&1 ; then
    echo -e "${YELLOW}Killing process on port 8080...${NC}"
    lsof -t -i:8080 | xargs kill -9 2>/dev/null || true
fi

if lsof -Pi :4200 -sTCP:LISTEN -t >/dev/null 2>&1 ; then
    echo -e "${YELLOW}Killing process on port 4200...${NC}"
    lsof -t -i:4200 | xargs kill -9 2>/dev/null || true
fi

echo -e "${GREEN}✓ All services stopped.${NC}"

