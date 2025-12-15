# Quick Start Guide

## Prerequisites
- Java 17 or higher
- Maven 3.6+
- Postman (for testing)

## Step-by-Step Setup

### 1. Open 6 Terminal Windows

You need to run each service in a separate terminal.

### 2. Start Services in Order

**Terminal 1 - User Service:**
```bash
cd user-service
mvn clean install
mvn spring-boot:run
```
Wait for: "Started UserServiceApplication" on port 8081

**Terminal 2 - Flight Service:**
```bash
cd flight-service
mvn clean install
mvn spring-boot:run
```
Wait for: "Started FlightServiceApplication" on port 8082

**Terminal 3 - Hotel Service:**
```bash
cd hotel-service
mvn clean install
mvn spring-boot:run
```
Wait for: "Started HotelServiceApplication" on port 8083

**Terminal 4 - Notification Service:**
```bash
cd notification-service
mvn clean install
mvn spring-boot:run
```
Wait for: "Started NotificationServiceApplication" on port 8086

**Terminal 5 - Payment Service:**
```bash
cd payment-service
mvn clean install
mvn spring-boot:run
```
Wait for: "Started PaymentServiceApplication" on port 8085

**Terminal 6 - Booking Service (Main Orchestrator):**
```bash
cd booking-service
mvn clean install
mvn spring-boot:run
```
Wait for: "Started BookingServiceApplication" on port 8084

### 3. Verify All Services Are Running

Check each service health:
- User Service: http://localhost:8081/api/users/1
- Flight Service: http://localhost:8082/api/flights/200
- Hotel Service: http://localhost:8083/api/hotels/55
- Notification Service: http://localhost:8086 (no direct test endpoint)
- Payment Service: http://localhost:8085 (no direct test endpoint)
- Booking Service: http://localhost:8084 (ready for booking)

### 4. Test the Complete Booking Flow

**Option A: Using Postman**
1. Import `postman-collection.json`
2. Run "Create Booking (Full Flow)" request
3. Watch the console logs in all terminals

**Option B: Using cURL**
```bash
curl -X POST http://localhost:8084/api/bookings \
  -H "Content-Type: application/json" \
  -d "{\"userId\":1,\"flightId\":200,\"hotelId\":55,\"travelDate\":\"2025-01-10\"}"
```

### 5. What Happens Behind the Scenes

When you create a booking, watch the terminal logs:

1. **Booking Service** validates user via **WebClient** → User Service
2. **Booking Service** checks flight via **Feign Client** → Flight Service
3. **Booking Service** checks hotel via **Feign Client** → Hotel Service
4. **Booking Service** creates PENDING booking
5. **Booking Service** calls **WebClient** → Payment Service
6. **Payment Service** calls **WebClient** → Booking Service (to confirm)
7. **Booking Service** updates booking to CONFIRMED
8. **Booking Service** calls **WebClient** → Notification Service

## Sample Data

### Users (User Service)
- ID: 1, Name: John Doe, Email: john@example.com (Active)
- ID: 2, Name: Jane Smith, Email: jane@example.com (Active)
- ID: 3, Name: Bob Wilson, Email: bob@example.com (Inactive)

### Flights (Flight Service)
- ID: 200, Flight: AA100, Route: New York → London, Price: $500 (Available)
- ID: 201, Flight: BA200, Route: Paris → Tokyo, Price: $800 (Available)
- ID: 202, Flight: UA300, Route: Los Angeles → Dubai, Price: $650 (Not Available)

### Hotels (Hotel Service)
- ID: 55, Name: Grand Plaza Hotel, Location: London, Price: $150/night (Available)
- ID: 56, Name: Ocean View Resort, Location: Miami, Price: $200/night (Available)
- ID: 57, Name: Mountain Lodge, Location: Denver, Price: $120/night (Not Available)

## Communication Summary

| From Service | To Service | Method | Purpose |
|--------------|------------|--------|---------|
| Booking | User | WebClient | Validate user |
| Booking | Flight | Feign Client | Check flight availability |
| Booking | Hotel | Feign Client | Check hotel availability |
| Booking | Payment | WebClient | Process payment |
| Payment | Booking | WebClient | Confirm booking |
| Booking | Notification | WebClient | Send notification |

## Troubleshooting

**Problem:** Service won't start
- Check if port is already in use
- Verify Java 17+ is installed: `java -version`
- Check Maven is installed: `mvn -version`

**Problem:** Connection refused errors
- Make sure all dependent services are running
- Check service URLs in application.properties
- Verify ports: 8081, 8082, 8083, 8084, 8085, 8086

**Problem:** Feign Client errors
- Ensure Flight and Hotel services are running
- Check Feign configuration in booking-service

**Problem:** WebClient errors
- Ensure target service is running
- Check WebClient configuration
- Verify request/response DTOs match

## Next Steps

1. Try booking with unavailable flight (ID: 202)
2. Try booking with inactive user (ID: 3)
3. Try booking with unavailable hotel (ID: 57)
4. Check H2 console: http://localhost:8084/h2-console
   - JDBC URL: jdbc:h2:mem:bookingdb
   - Username: sa
   - Password: (leave empty)

## Assignment Checklist

✅ 6 Microservices implemented
✅ Spring Boot 3+ with Java 17+
✅ Feign Client used (Flight & Hotel)
✅ WebClient used (User, Payment, Notification)
✅ Controllers, Services, DTOs, Entities
✅ Exception handling
✅ Proper response models
✅ Each service on different port
✅ Postman collection included
✅ README with architecture diagram
