#!/bin/bash

# Quick test script to verify backend API is working

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${YELLOW}Testing Backend API Connection...${NC}"
echo ""

# Test health endpoint
echo -e "1. Testing health endpoint..."
HEALTH=$(curl -s http://localhost:8080/actuator/health)
if [[ $HEALTH == *"UP"* ]]; then
    echo -e "${GREEN}✓ Backend is UP${NC}"
else
    echo -e "${RED}✗ Backend is DOWN${NC}"
    exit 1
fi

# Test dashboard endpoint
echo -e "\n2. Testing dashboard endpoint..."
DASHBOARD=$(curl -s http://localhost:8080/api/dashboard)
if [[ $DASHBOARD == *"assetCount"* ]]; then
    echo -e "${GREEN}✓ Dashboard endpoint works${NC}"
    echo "   Sample data: $DASHBOARD" | head -c 100
    echo "..."
else
    echo -e "${RED}✗ Dashboard endpoint failed${NC}"
    echo "   Response: $DASHBOARD"
    exit 1
fi

# Test assets endpoint
echo -e "\n3. Testing assets endpoint..."
ASSETS=$(curl -s http://localhost:8080/api/assets)
if [[ $ASSETS == *"["* ]]; then
    echo -e "${GREEN}✓ Assets endpoint works${NC}"
    ASSET_COUNT=$(echo $ASSETS | grep -o "id" | wc -l)
    echo "   Found $ASSET_COUNT assets"
else
    echo -e "${RED}✗ Assets endpoint failed${NC}"
    exit 1
fi

# Test telemetry endpoint
echo -e "\n4. Testing telemetry endpoint..."
TELEMETRY=$(curl -s http://localhost:8080/api/telemetry/recent)
if [[ $TELEMETRY == *"["* ]]; then
    echo -e "${GREEN}✓ Telemetry endpoint works${NC}"
else
    echo -e "${RED}✗ Telemetry endpoint failed${NC}"
    exit 1
fi

# Test alerts endpoint
echo -e "\n5. Testing alerts endpoint..."
ALERTS=$(curl -s http://localhost:8080/api/alerts)
if [[ $ALERTS == *"["* ]]; then
    echo -e "${GREEN}✓ Alerts endpoint works${NC}"
else
    echo -e "${RED}✗ Alerts endpoint failed${NC}"
    exit 1
fi

echo ""
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}✓ All API endpoints are working!${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""
echo "Frontend should now be able to fetch data."
echo "Open http://localhost:4200 in your browser."

