#!/bin/bash

echo "Starting MMIS Frontend..."
echo "=========================="
echo ""

# Check if node_modules exists
if [ ! -d "node_modules" ]; then
    echo "Installing dependencies (first time only)..."
    npm install
    echo ""
fi

echo "Starting Vite dev server..."
echo "Frontend will be available at: http://localhost:5173"
echo ""
echo "Make sure backend is running on http://localhost:8080"
echo ""
npm run dev
