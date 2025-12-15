# Communication Flow Documentation

## Architecture Diagram

```
                           ┌─────────────────────────────────────┐
                           │     CLIENT (Postman/Browser)        │
                           └──────────────┬──────────────────────┘
                                          │
                                          │ HTTP POST
                                          │ /api/bookings
                                          ▼
                           ┌─────────────────────────────────────┐
                           │      BOOKING SERVICE (8084)         │
                           │      Main Orchestrator              │
                           │  - BookingController                │
                           │  - BookingService                   │
                           │  - FlightClient (Feign)             │
                           │  - HotelClient (Feign)              │
                           │  - WebClient (User, Payment, Notif) │
                           └──┬────┬────┬────┬────┬──────────────┘
                              │    │    │    │    │
                ┌─────────────┘    │    │    │    └─────────────┐
                │                  │    │    │                  │
                │ WebClient        │    │    │                  │ WebClient
                │                  │    │    │                  │
                ▼                  │    │    │                  ▼
    ┌──────────────────┐           │    │    │      ┌──────────────────┐
    │  USER SERVICE    │           │    │    │      │ NOTIFICATION     │
    │    (8081)        │           │    │    │      │   SERVICE        │
    │                  │           │    │    │      │    (8086)        │
    │ - UserController │           │    │    │      │ - NotifController│
    │ - UserService    │           │    │    │      │ - NotifService   │
    │ - UserRepository │           │    │    │      └──────────────────┘
    │ - H2 Database    │           │    │    │
    └──────────────────┘           │    │    │
                                   │    │    │
                        Feign      │    │    │      WebClient
                        Client     │    │    │
                                   │    │    │
                                   ▼    ▼    ▼
                    ┌──────────────────┐  ┌──────────────────┐
                    │ FLIGHT SERVICE   │  │  HOTEL SERVICE   │
                    │    (8082)        │  │    (8083)        │
                    │                  │  │                  │
                    │ - FlightCtrl     │  │ - HotelCtrl      │
                    │ - FlightService  │  │ - HotelService   │
                    │ - FlightRepo     │  │ - HotelRepo      │
                    │ - H2 Database    │  │ - H2 Database    │
                    └──────────────────┘  └──────────────────┘
                                   ▲
                                   │
                                   │ WebClient
                                   │ (Callback)
                                   │
                           ┌───────┴──────────┐
                           │ PAYMENT SERVICE  │
                           │    (8085)        │
                           │                  │
                           │ - PaymentCtrl    │
                           │ - PaymentService │
                           │ - WebClient      │
                           └──────────────────┘
```

## Detailed Communication Flow

### Sequence Diagram

```
Client          Booking         User          Flight        Hotel         Payment       Notification
  |               |               |              |             |              |               |
  |--POST-------->|               |              |             |              |               |
  |  /bookings    |               |              |             |              |               |
  |               |               |              |             |              |               |
  |               |--WebClient--->|              |             |              |               |
  |               |  GET /users/1 |              |             |              |               |
  |               |<--UserData----|              |             |              |               |
  |               |               |              |             |              |               |
  |               |--Feign Client--------------->|             |              |               |
  |               |     GET /flights/200         |             |              |               |
  |               |<--FlightData-----------------|             |              |               |
  |               |               |              |             |              |               |
  |               |--Feign Client------------------------------>|              |               |
  |               |        GET /hotels/55                       |              |               |
  |               |<--HotelData---------------------------------|              |               |
  |               |               |              |             |              |               |
  |               |--Calculate Total Cost        |             |              |               |
  |               |--Save PENDING Booking        |             |              |               |
  |               |               |              |             |              |               |
  |               |--WebClient------------------------------------------->|               |
  |               |        POST /payments/process                        |               |
  |               |               |              |             |          |               |
  |               |               |              |             |          |--WebClient--->|
  |               |<--Confirm Booking (Callback)-------------------------| PUT /confirm  |
  |               |               |              |             |          |               |
  |               |--Update to CONFIRMED         |             |          |               |
  |               |               |              |             |          |               |
  |               |--WebClient----------------------------------------------------------->|
  |               |                    POST /notifications/send                          |
  |               |<--Notification Sent----------------------------------------------------|
  |               |               |              |             |          |               |
  |<--Response----|               |              |             |          |               |
  |  BookingData  |               |              |             |          |               |
```

## Communication Matrix

| Source Service | Target Service | Method | Endpoint | Purpose | Data Sent | Data Received |
|----------------|----------------|--------|----------|---------|-----------|---------------|
| Booking | User | WebClient | GET /api/users/{id} | Validate user | userId | UserResponse |
| Booking | Flight | Feign Client | GET /api/flights/{id} | Check availability | flightId | FlightResponse |
| Booking | Hotel | Feign Client | GET /api/hotels/{id} | Check availability | hotelId | HotelResponse |
| Booking | Payment | WebClient | POST /api/payments/process | Process payment | PaymentRequest | PaymentResponse |
| Payment | Booking | WebClient | PUT /api/bookings/{id}/confirm | Confirm booking | BookingConfirmRequest | BookingResponse |
| Booking | Notification | WebClient | POST /api/notifications/send | Send notification | NotificationRequest | NotificationResponse |

## Technology Stack per Service

### User Service
- **Framework:** Spring Boot 3.2.0
- **Database:** H2 (in-memory)
- **Dependencies:** Spring Web, Spring Data JPA, Lombok
- **Communication:** Receives REST calls

### Flight Service
- **Framework:** Spring Boot 3.2.0
- **Database:** H2 (in-memory)
- **Dependencies:** Spring Web, Spring Data JPA, Lombok
- **Communication:** Receives Feign Client calls

### Hotel Service
- **Framework:** Spring Boot 3.2.0
- **Database:** H2 (in-memory)
- **Dependencies:** Spring Web, Spring Data JPA, Lombok
- **Communication:** Receives Feign Client calls

### Booking Service (Orchestrator)
- **Framework:** Spring Boot 3.2.0
- **Database:** H2 (in-memory)
- **Dependencies:** 
  - Spring Web
  - Spring Data JPA
  - Spring WebFlux (WebClient)
  - Spring Cloud OpenFeign
  - Lombok
- **Communication:** 
  - Makes WebClient calls (User, Payment, Notification)
  - Makes Feign Client calls (Flight, Hotel)
  - Receives REST calls from Client
  - Receives callback from Payment Service

### Payment Service
- **Framework:** Spring Boot 3.2.0
- **Dependencies:** Spring Web, Spring WebFlux (WebClient), Lombok
- **Communication:** 
  - Receives WebClient calls from Booking
  - Makes WebClient callback to Booking

### Notification Service
- **Framework:** Spring Boot 3.2.0
- **Dependencies:** Spring Web, Lombok
- **Communication:** Receives WebClient calls

## Data Flow Example

### Request
```json
POST http://localhost:8084/api/bookings
{
  "userId": 1,
  "flightId": 200,
  "hotelId": 55,
  "travelDate": "2025-01-10"
}
```

### Step-by-Step Data Transformation

**Step 1: User Validation**
```
Request:  GET http://localhost:8081/api/users/1
Response: {
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com",
  "phone": "+1234567890",
  "active": true
}
```

**Step 2: Flight Check**
```
Request:  GET http://localhost:8082/api/flights/200
Response: {
  "id": 200,
  "flightNumber": "AA100",
  "origin": "New York",
  "destination": "London",
  "price": 500.0,
  "availableSeats": 50,
  "available": true
}
```

**Step 3: Hotel Check**
```
Request:  GET http://localhost:8083/api/hotels/55
Response: {
  "id": 55,
  "name": "Grand Plaza Hotel",
  "location": "London",
  "pricePerNight": 150.0,
  "availableRooms": 20,
  "available": true
}
```

**Step 4: Create Booking**
```
Database Insert: {
  "id": 1,
  "userId": 1,
  "flightId": 200,
  "hotelId": 55,
  "travelDate": "2025-01-10",
  "totalCost": 650.0,
  "status": "PENDING",
  "createdAt": "2025-01-05T10:30:00",
  "updatedAt": "2025-01-05T10:30:00"
}
```

**Step 5: Process Payment**
```
Request:  POST http://localhost:8085/api/payments/process
Body: {
  "bookingId": 1,
  "amount": 650.0,
  "paymentMethod": "CREDIT_CARD"
}
Response: {
  "paymentId": 5432,
  "bookingId": 1,
  "status": "SUCCESS",
  "message": "Payment processed successfully"
}
```

**Step 6: Confirm Booking (Callback)**
```
Request:  PUT http://localhost:8084/api/bookings/1/confirm
Body: {
  "bookingId": 1,
  "status": "CONFIRMED"
}
Database Update: status = "CONFIRMED"
```

**Step 7: Send Notification**
```
Request:  POST http://localhost:8086/api/notifications/send
Body: {
  "email": "john@example.com",
  "message": "Your booking #1 has been created successfully!",
  "type": "BOOKING_CONFIRMATION"
}
Response: {
  "sent": true,
  "message": "Notification sent successfully to john@example.com"
}
```

**Final Response to Client**
```json
{
  "bookingId": 1,
  "userId": 1,
  "flightId": 200,
  "hotelId": 55,
  "travelDate": "2025-01-10",
  "totalCost": 650.0,
  "status": "PENDING",
  "message": "Booking created successfully. Payment processing..."
}
```

## Error Handling Scenarios

### Scenario 1: Inactive User
```
Request: userId = 3 (Bob Wilson - Inactive)
Error: "User is not active"
Status: 500 Internal Server Error
No booking created
```

### Scenario 2: Unavailable Flight
```
Request: flightId = 202 (0 seats available)
Error: "Flight not available"
Status: 500 Internal Server Error
No booking created
```

### Scenario 3: Unavailable Hotel
```
Request: hotelId = 57 (0 rooms available)
Error: "Hotel not available"
Status: 500 Internal Server Error
No booking created
```

### Scenario 4: Service Down
```
If User Service is down:
Error: "Connection refused: localhost:8081"
Status: 500 Internal Server Error
No booking created
```

## Performance Considerations

### Why WebClient?
- **Non-blocking:** Doesn't wait idle for response
- **Reactive:** Can handle multiple requests efficiently
- **Modern:** Recommended by Spring for new projects
- **Scalable:** Better resource utilization

### Why Feign Client?
- **Declarative:** Simple interface-based approach
- **Less Code:** No manual HTTP client setup
- **Type-Safe:** Compile-time checking
- **Easy to Test:** Can mock interfaces easily

### Comparison

| Feature | WebClient | Feign Client |
|---------|-----------|--------------|
| Style | Programmatic | Declarative |
| Blocking | Non-blocking | Blocking |
| Code | More verbose | Less code |
| Learning Curve | Steeper | Easier |
| Performance | Better for I/O | Good for simple calls |
| Use Case | Complex flows | Simple REST calls |

## Monitoring & Debugging

### Console Logs to Watch

**Booking Service Console:**
```
Step 1: Validating user via WebClient...
✓ User validated: John Doe

Step 2: Checking flight via Feign Client...
✓ Flight available: AA100

Step 3: Checking hotel via Feign Client...
✓ Hotel available: Grand Plaza Hotel

Step 4: Total cost calculated: $650.0

Step 5: Creating PENDING booking...
✓ Booking created with ID: 1

Step 6: Processing payment via WebClient...
✓ Payment initiated

Step 7: Sending notification via WebClient...
✓ Notification sent
```

**Payment Service Console:**
```
=== PAYMENT PROCESSING ===
Booking ID: 1
Amount: $650.0
Method: CREDIT_CARD
Payment ID: 5432
Status: SUCCESS
=========================
Booking confirmed via WebClient: 1
```

**Notification Service Console:**
```
=== NOTIFICATION SENT ===
To: john@example.com
Type: BOOKING_CONFIRMATION
Message: Your booking #1 has been created successfully!
========================
```

## Testing Checklist

- [ ] All 6 services start successfully
- [ ] User Service returns user data
- [ ] Flight Service returns flight data
- [ ] Hotel Service returns hotel data
- [ ] Booking Service creates booking
- [ ] Payment Service processes payment
- [ ] Notification Service sends notification
- [ ] Complete flow works end-to-end
- [ ] Error handling works (inactive user)
- [ ] Error handling works (unavailable flight)
- [ ] Error handling works (unavailable hotel)
- [ ] Postman collection works
- [ ] Console logs show communication

## Submission Checklist

- [ ] All source code in GitHub repository
- [ ] README.md with architecture diagram
- [ ] QUICK_START.md with setup instructions
- [ ] Postman collection (postman-collection.json)
- [ ] Screenshots of successful booking
- [ ] Screenshots of service logs
- [ ] Communication flow documentation
- [ ] All services run on different ports
- [ ] Feign Client used for Flight & Hotel
- [ ] WebClient used for User, Payment, Notification
- [ ] No RestTemplate used
- [ ] Spring Boot 3+ and Java 17+
