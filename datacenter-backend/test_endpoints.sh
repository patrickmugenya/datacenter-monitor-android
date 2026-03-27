#!/bin/bash

# System Metrics API Test Script
# This script tests both the /health and /metrics endpoints

echo "========================================="
echo "System Metrics API - Endpoint Tests"
echo "========================================="
echo ""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Base URL
BASE_URL="http://localhost:8080"

# Test 1: Health Endpoint
echo "Test 1: Testing /health endpoint..."
echo "-----------------------------------"
HEALTH_RESPONSE=$(curl -s -w "\n%{http_code}" "${BASE_URL}/health")
HTTP_CODE=$(echo "$HEALTH_RESPONSE" | tail -n1)
BODY=$(echo "$HEALTH_RESPONSE" | sed '$d')

if [ "$HTTP_CODE" -eq 200 ]; then
    echo -e "${GREEN}✓ Health check passed${NC}"
    echo "Response: $BODY"
else
    echo -e "${RED}✗ Health check failed (HTTP $HTTP_CODE)${NC}"
    echo "Response: $BODY"
fi
echo ""

# Test 2: Metrics Endpoint
echo "Test 2: Testing /metrics endpoint..."
echo "------------------------------------"
METRICS_RESPONSE=$(curl -s -w "\n%{http_code}" "${BASE_URL}/metrics")
HTTP_CODE=$(echo "$METRICS_RESPONSE" | tail -n1)
BODY=$(echo "$METRICS_RESPONSE" | sed '$d')

if [ "$HTTP_CODE" -eq 200 ]; then
    echo -e "${GREEN}✓ Metrics endpoint passed${NC}"
    echo "Response:"
    echo "$BODY" | python3 -m json.tool 2>/dev/null || echo "$BODY"
else
    echo -e "${RED}✗ Metrics endpoint failed (HTTP $HTTP_CODE)${NC}"
    echo "Response: $BODY"
fi
echo ""

# Test 3: Pretty-print metrics
echo "Test 3: Formatted Metrics Output..."
echo "------------------------------------"
if [ "$HTTP_CODE" -eq 200 ]; then
    CPU=$(echo "$BODY" | python3 -c "import sys, json; print(json.load(sys.stdin)['cpu'])" 2>/dev/null)
    MEMORY=$(echo "$BODY" | python3 -c "import sys, json; print(json.load(sys.stdin)['memory'])" 2>/dev/null)
    DISK=$(echo "$BODY" | python3 -c "import sys, json; print(json.load(sys.stdin)['disk'])" 2>/dev/null)
    STATUS=$(echo "$BODY" | python3 -c "import sys, json; print(json.load(sys.stdin)['status'])" 2>/dev/null)
    
    echo -e "Status:  ${GREEN}$STATUS${NC}"
    echo "CPU:     $CPU"
    echo "Memory:  $MEMORY"
    echo "Disk:    $DISK"
fi
echo ""

# Test 4: Multiple requests to check consistency
echo "Test 4: Testing multiple requests..."
echo "------------------------------------"
echo "Making 5 consecutive requests to check consistency..."
for i in {1..5}; do
    RESPONSE=$(curl -s "${BASE_URL}/metrics")
    CPU=$(echo "$RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['cpu'])" 2>/dev/null)
    echo "Request $i: CPU = $CPU"
    sleep 1
done
echo ""

echo "========================================="
echo "All tests completed!"
echo "========================================="
