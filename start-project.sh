#!/bin/bash

echo "Starting Smart Expense Splitter..."
echo

echo "Starting Backend (Spring Boot)..."
cd backend
mvn spring-boot:run &
BACKEND_PID=$!

echo "Waiting for backend to start..."
sleep 10

echo "Starting Frontend (React)..."
cd ../frontend
npm start &
FRONTEND_PID=$!

echo
echo "Both services are starting..."
echo "Backend will be available at: http://localhost:8080"
echo "Frontend will be available at: http://localhost:3000"
echo
echo "Press Ctrl+C to stop both services..."

# Wait for user to stop
trap "echo 'Stopping services...'; kill $BACKEND_PID $FRONTEND_PID; exit" INT
wait
