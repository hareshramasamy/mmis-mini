#!/bin/bash

# Comprehensive API Testing Script for MMIS
# Make sure backend is running on http://localhost:8080

echo "========================================="
echo "MMIS API Endpoint Testing"
echo "========================================="
echo ""

BASE_URL="http://localhost:8080/api"

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

test_endpoint() {
    local method=$1
    local endpoint=$2
    local description=$3
    local data=$4
    
    echo -e "${YELLOW}Testing: ${description}${NC}"
    echo "  ${method} ${endpoint}"
    
    if [ -n "$data" ]; then
        response=$(curl -s -w "\n%{http_code}" -X "$method" "$endpoint" \
            -H "Content-Type: application/json" \
            -d "$data")
    else
        response=$(curl -s -w "\n%{http_code}" -X "$method" "$endpoint")
    fi
    
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')
    
    if [ "$http_code" -ge 200 ] && [ "$http_code" -lt 300 ]; then
        echo -e "  ${GREEN}✓ Success (HTTP $http_code)${NC}"
        echo "$body" | python3 -m json.tool 2>/dev/null || echo "$body" | head -5
    else
        echo -e "  ${RED}✗ Failed (HTTP $http_code)${NC}"
        echo "$body" | head -3
    fi
    echo ""
}

# 1. Metrics
test_endpoint "GET" "$BASE_URL/metrics" "Get Dashboard Metrics"

# 2. Assets - List All
test_endpoint "GET" "$BASE_URL/assets" "Get All Assets"

# 3. Assets - Get by ID
test_endpoint "GET" "$BASE_URL/assets/1" "Get Asset by ID (ID: 1)"

# 4. Assets - Create New
test_endpoint "POST" "$BASE_URL/assets" "Create New Asset" \
    '{"assetCode":"TEST-ASSET","name":"Test Asset Created","location":"Test Location","status":"ACTIVE"}'

# 5. Assets - Update (using ID 1)
test_endpoint "PUT" "$BASE_URL/assets/1" "Update Asset (ID: 1)" \
    '{"assetCode":"TRN-001","name":"Train Engine Alpha Updated","location":"Platform 1 Updated","status":"ACTIVE"}'

# 6. Work Orders - List All
test_endpoint "GET" "$BASE_URL/workorders" "Get All Work Orders"

# 7. Work Orders - Filter by Status
test_endpoint "GET" "$BASE_URL/workorders?status=OPEN" "Get Work Orders (Status: OPEN)"
test_endpoint "GET" "$BASE_URL/workorders?status=CLOSED" "Get Work Orders (Status: CLOSED)"

# 8. Work Orders - Get by ID
test_endpoint "GET" "$BASE_URL/workorders/1" "Get Work Order by ID (ID: 1)"

# 9. Work Orders - Create New
test_endpoint "POST" "$BASE_URL/workorders" "Create New Work Order" \
    '{"assetId":1,"description":"Test work order from API","status":"OPEN","severity":"LOW"}'

# 10. Work Orders - Close
test_endpoint "PATCH" "$BASE_URL/workorders/1/close" "Close Work Order (ID: 1)"

# 11. Maintenance Plans - List All
test_endpoint "GET" "$BASE_URL/maintenance/plans" "Get All Maintenance Plans"

# 12. Maintenance Plans - Get Overdue
test_endpoint "GET" "$BASE_URL/maintenance/overdue" "Get Overdue Maintenance Plans"

# 13. Maintenance Plans - Create New
test_endpoint "POST" "$BASE_URL/maintenance/plans" "Create New Maintenance Plan" \
    '{"assetId":2,"frequencyDays":45,"lastPerformedDate":"2025-11-01","nextDueDate":"2025-12-16"}'

echo "========================================="
echo -e "${GREEN}Testing Complete!${NC}"
echo "========================================="
