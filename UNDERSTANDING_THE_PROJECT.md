# Understanding the Smart Travel Booking Platform

## What Are Microservices?

Think of microservices like a restaurant:
- **Monolithic App**: One person does everything (takes orders, cooks, serves, handles payment)
- **Microservices**: Specialized staff (waiter, chef, cashier, manager) - each does one job well

## Your 6 Microservices Explained

### 1. User Service (Port 8081)
**What it does:** Stores and validates user information
**Like:** The membership desk at a hotel
**Data:** User ID, name, email, phone, active status

### 2. Flight Service (Port 8082)
**What it does:** Manages flight information and availability
**Like:** The airline ticket counter
**Data:** Flight number, origin, destination, price, available seats

### 3. Hotel Service (Port 8083)
**What it does:** Manages hotel information and room availability
**Like:** The hotel reservation desk
**Data:** Hotel name, location, price per night, available rooms

### 4. Notification Service (Port 8086)
**What it does:** Sends notifications to users
**Like:** The messenger who delivers confirmation letters
**Data:** Email, message, notification type

### 5. Payment Service (Port 8085)
**What it does:** Processes payments and confirms bookings
**Like:** The cashier who takes your money
**Data:** Payment ID, booking ID, amount, payment method

### 6. Booking Service (Port 8084) - THE ORCHESTRATOR
**What it does:** Coordinates all other services to complete a booking
**Like:** The travel agent who talks to everyone on your behalf
**Data:** Booking ID, user ID, flight ID, hotel ID, total cost, status

## Communication Methods Explained

### WebClient (Modern, Reactive)
- **What:** A non-blocking HTTP client
- **Like:** Sending a text message and continuing with other tasks while waiting for reply
- **Used for:** User validation, Payment processing, Notifications
- **Code example:**
```java
webClient.get()
    .uri("http://localhost:8081/api/users/1")
    .retrieve()
    .bodyToMono(UserResponse.class)
    .block();
```

### Feign Client (Declarative, Simple)
- **What:** A simplified REST client that looks like a Java interface
- **Like:** Having a phone with speed dial - just press one button
- **Used for:** Flight and Hotel availability checks
- **Code example:**
```java
@FeignClient(name = "flight-service", url = "http://localhost:8082")
public interface FlightClient {
    @GetMapping("/api/flights/{id}")
    FlightResponse getFlightById(@PathVariable Long id);
}
```

## The Complete Booking Flow (Step by Step)

Let's say John wants to book a trip:

```
Request: POST http://localhost:8084/api/bookings
{
  "userId": 1,
  "flightId": 200,
  "hotelId": 55,
  "travelDate": "2025-01-10"
}
```

### What Happens:

**Step 1: Validate User (WebClient)**
```
Booking Service → User Service
"Is user ID 1 valid and active?"
User Service → Booking Service
"Yes! John Doe, john@example.com, Active"
```

**Step 2: Check Flight (Feign Client)**
```
Booking Service → Flight Service
"Is flight 200 available?"
Flight Service → Booking Service
"Yes! AA100, New York→London, $500, 50 seats available"
```

**Step 3: Check Hotel (Feign Client)**
```
Booking Service → Hotel Service
"Is hotel 55 available?"
Hotel Service → Booking Service
"Yes! Grand Plaza Hotel, London, $150/night, 20 rooms available"
```

**Step 4: Calculate Cost**
```
Booking Service (internal calculation)
Flight: $500 + Hotel: $150 = Total: $650
```

**Step 5: Create PENDING Booking**
```
Booking Service → Database
Save booking with status "PENDING"
Booking ID: 1 created
```

**Step 6: Process Payment (WebClient)**
```
Booking Service → Payment Service
"Process payment of $650 for booking #1"
Payment Service processes...
Payment Service → Booking Service (callback)
"Payment successful! Confirm booking #1"
```

**Step 7: Update to CONFIRMED**
```
Booking Service → Database
Update booking #1 status to "CONFIRMED"
```

**Step 8: Send Notification (WebClient)**
```
Booking Service → Notification Service
"Send confirmation to john@example.com"
Notification Service sends email
```

**Final Response:**
```json
{
  "bookingId": 1,
  "userId": 1,
  "flightId": 200,
  "hotelId": 55,
  "travelDate": "2025-01-10",
  "totalCost": 650.0,
  "status": "CONFIRMED",
  "message": "Booking created successfully"
}
```

## Key Concepts

### 1. DTOs (Data Transfer Objects)
**What:** Simple objects to transfer data between services
**Why:** Keep services independent - they only share data, not code
**Example:** `UserResponse`, `FlightResponse`, `BookingRequest`

### 2. Entities
**What:** Database table representations
**Why:** Store data permanently
**Example:** `User`, `Flight`, `Hotel`, `Booking`

### 3. Controllers
**What:** Handle HTTP requests (the API endpoints)
**Why:** Entry point for external requests
**Example:** `@PostMapping("/api/bookings")`

### 4. Services
**What:** Business logic layer
**Why:** Keep logic separate from controllers
**Example:** `BookingService.createBooking()`

### 5. Repositories
**What:** Database access layer
**Why:** Simple CRUD operations
**Example:** `BookingRepository extends JpaRepository`

## Project Structure Explained

```
user-service/
├── src/main/java/com/travel/user/
│   ├── UserServiceApplication.java    ← Main entry point
│   ├── controller/
│   │   └── UserController.java        ← API endpoints
│   ├── service/
│   │   └── UserService.java           ← Business logic
│   ├── repository/
│   │   └── UserRepository.java        ← Database access
│   ├── entity/
│   │   └── User.java                  ← Database table
│   ├── dto/
│   │   └── UserResponse.java          ← Data transfer
│   └── config/
│       └── DataInitializer.java       ← Sample data
├── src/main/resources/
│   └── application.properties         ← Configuration
└── pom.xml                            ← Dependencies
```

## Technologies Used

### Spring Boot 3
- Modern Java framework for building microservices
- Auto-configuration, embedded server, easy setup

### Spring Data JPA
- Simplifies database operations
- No need to write SQL queries

### H2 Database
- In-memory database (data resets on restart)
- Perfect for development and testing

### Lombok
- Reduces boilerplate code
- `@Data` generates getters, setters, toString, etc.

### Spring Cloud OpenFeign
- Declarative REST client
- Makes HTTP calls look like method calls

### Spring WebFlux (WebClient)
- Reactive, non-blocking HTTP client
- Better performance for I/O operations

## Common Issues & Solutions

### Issue 1: Port Already in Use
**Error:** "Port 8081 is already in use"
**Solution:** 
- Kill the process using that port
- Or change port in `application.properties`

### Issue 2: Connection Refused
**Error:** "Connection refused: localhost:8082"
**Solution:** 
- Make sure the target service is running
- Check the URL in configuration

### Issue 3: Feign Client Not Found
**Error:** "No Feign Client for loading"
**Solution:** 
- Add `@EnableFeignClients` to main application class
- Check Feign dependency in pom.xml

### Issue 4: User/Flight/Hotel Not Found
**Error:** "User not found with id: 1"
**Solution:** 
- Check DataInitializer is running
- Verify H2 database has sample data

## Testing Strategy

### 1. Test Individual Services First
```bash
# Test User Service
curl http://localhost:8081/api/users/1

# Test Flight Service
curl http://localhost:8082/api/flights/200

# Test Hotel Service
curl http://localhost:8083/api/hotels/55
```

### 2. Test the Complete Flow
```bash
# Create a booking (tests all services)
curl -X POST http://localhost:8084/api/bookings \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"flightId":200,"hotelId":55,"travelDate":"2025-01-10"}'
```

### 3. Test Error Scenarios
```bash
# Try inactive user
curl -X POST http://localhost:8084/api/bookings \
  -H "Content-Type: application/json" \
  -d '{"userId":3,"flightId":200,"hotelId":55,"travelDate":"2025-01-10"}'

# Try unavailable flight
curl -X POST http://localhost:8084/api/bookings \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"flightId":202,"hotelId":55,"travelDate":"2025-01-10"}'
```

## Assignment Requirements Checklist

✅ **6 Microservices:** User, Flight, Hotel, Booking, Payment, Notification
✅ **Spring Boot 3+:** Version 3.2.0
✅ **Java 17+:** Compatible with Java 17 and above
✅ **Feign Client:** Used for Flight and Hotel communication
✅ **WebClient:** Used for User, Payment, and Notification
✅ **Controllers:** All services have REST controllers
✅ **Services:** Business logic separated
✅ **DTOs:** Request/Response objects
✅ **Entities:** Database models
✅ **Exception Handling:** RuntimeException with messages
✅ **Different Ports:** 8081-8086
✅ **Postman Collection:** Included
✅ **README:** With architecture diagram
✅ **Communication Flow:** Documented

## Next Steps for Learning

1. **Understand the flow:** Read through BookingService.java
2. **Run the project:** Follow QUICK_START.md
3. **Test with Postman:** Import the collection
4. **Watch the logs:** See services communicate
5. **Modify the code:** Try adding new features
6. **Add error handling:** Improve exception handling
7. **Add validation:** Validate input data
8. **Add logging:** Use SLF4J for better logs

## Resources

- Spring Boot Docs: https://spring.io/projects/spring-boot
- Feign Client: https://spring.io/projects/spring-cloud-openfeign
- WebClient: https://docs.spring.io/spring-framework/reference/web/webflux-webclient.html
- Microservices Pattern: https://microservices.io/

## Questions to Test Your Understanding

1. What's the difference between Feign Client and WebClient?
2. Why is Booking Service called the "orchestrator"?
3. What happens if the Payment Service is down?
4. How does the Payment Service confirm the booking?
5. Why do we use DTOs instead of Entities for communication?
6. What is the purpose of @EnableFeignClients?
7. Why does each service run on a different port?
8. What would happen if we used RestTemplate instead?

Good luck with your assignment! 🚀
