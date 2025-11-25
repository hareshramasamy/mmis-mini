#!/bin/bash

# Simple API Testing Script for MMIS
# Make sure backend is running on http://localhost:8080

echo "Testing MMIS API Endpoints..."
echo "================================"
echo ""

echo "1. Testing Assets API..."
curl -s http://localhost:8080/api/assets | jq 'length' 2>/dev/null || echo "Install jq for better output, or check: curl http://localhost:8080/api/assets"
echo ""

echo "2. Testing Metrics API..."
curl -s http://localhost:8080/api/metrics | jq '.' 2>/dev/null || curl -s http://localhost:8080/api/metrics
echo ""
echo ""

echo "3. Testing Work Orders API..."
curl -s http://localhost:8080/api/workorders | jq 'length' 2>/dev/null || echo "Check: curl http://localhost:8080/api/workorders"
echo ""

echo "4. Testing Maintenance Plans API..."
curl -s http://localhost:8080/api/maintenance/plans | jq 'length' 2>/dev/null || echo "Check: curl http://localhost:8080/api/maintenance/plans"
echo ""

echo "5. Testing Overdue Maintenance API..."
curl -s http://localhost:8080/api/maintenance/overdue | jq 'length' 2>/dev/null || echo "Check: curl http://localhost:8080/api/maintenance/overdue"
echo ""

echo "================================"
echo "API Test Complete!"
echo "If you see numbers above, the API is working correctly."
