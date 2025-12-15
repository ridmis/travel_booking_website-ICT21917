# Smart Travel Booking Platform

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                      BOOKING SERVICE                         │
│                    (Main Orchestrator)                       │
│                        Port: 8084                            │
└──────┬────────┬────────┬────────┬──────────────────────────┘
       │        │        │        │
       │        │        │        │
   WebClient  Feign   Feign   WebClient
       │        │        │        │
       ▼        ▼        ▼        ▼
   ┌─────┐ ┌────────┐ ┌───────┐ ┌──────────────┐
   │USER │ │FLIGHT  │ │HOTEL  │ │NOTIFICATION  │
   │8081 │ │8082    │ │8083   │ │8086          │
   └─────┘ └────────┘ └───────┘ └──────────────┘
       ▲
       │
   WebClient
       │
   ┌─────────┐
   │PAYMENT  │
   │8085     │
   └─────────┘
```

## Services & Ports

| Service | Port | Description |
|---------|------|-------------|
| User Service | 8081 | Manages user information |
| Flight Service | 8082 | Manages flight availability |
| Hotel Service | 8083 | Manages hotel availability |
| Booking Service | 8084 | Main orchestrator |
| Payment Service | 8085 | Processes payments |
| Notification Service | 8086 | Sends notifications |

## Booking Flow

1. Client sends booking request to Booking Service
2. Booking Service validates user (WebClient → User Service)
3. Booking Service checks flight availability (Feign → Flight Service)
4. Booking Service checks hotel availability (Feign → Hotel Service)
5. Booking Service creates PENDING booking
6. Booking Service requests payment (WebClient → Payment Service)
7. Payment Service confirms payment (WebClient → Booking Service)
8. Booking Service updates to CONFIRMED
9. Booking Service sends notification (WebClient → Notification Service)

## Technologies

- Java 17+
- Spring Boot 3+
- Spring Cloud OpenFeign
- Spring WebFlux (WebClient)
- H2 Database (in-memory)
- Maven

## Running the Services

Start each service in order:
```bash
cd user-service && mvn spring-boot:run
cd flight-service && mvn spring-boot:run
cd hotel-service && mvn spring-boot:run
cd notification-service && mvn spring-boot:run
cd payment-service && mvn spring-boot:run
cd booking-service && mvn spring-boot:run
```

## Testing

Import the Postman collection and test the booking flow.

Sample booking request:
```json
POST http://localhost:8084/api/bookings
{
  "userId": 1,
  "flightId": 200,
  "hotelId": 55,
  "travelDate": "2025-01-10"
}
```
