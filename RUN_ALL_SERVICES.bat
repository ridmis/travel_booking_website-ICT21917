@echo off
echo ========================================
echo Smart Travel Booking Platform
echo Starting All Services...
echo ========================================
echo.

echo Starting User Service on port 8081...
start cmd /k "cd user-service && mvn spring-boot:run"
timeout /t 15

echo Starting Flight Service on port 8082...
start cmd /k "cd flight-service && mvn spring-boot:run"
timeout /t 15

echo Starting Hotel Service on port 8083...
start cmd /k "cd hotel-service && mvn spring-boot:run"
timeout /t 15

echo Starting Notification Service on port 8086...
start cmd /k "cd notification-service && mvn spring-boot:run"
timeout /t 15

echo Starting Payment Service on port 8085...
start cmd /k "cd payment-service && mvn spring-boot:run"
timeout /t 15

echo Starting Booking Service on port 8084...
start cmd /k "cd booking-service && mvn spring-boot:run"

echo.
echo ========================================
echo All services are starting!
echo Wait for all services to fully start
echo Then test: http://localhost:8084/api/bookings
echo ========================================
pause
