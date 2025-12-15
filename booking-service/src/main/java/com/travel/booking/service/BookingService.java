package com.travel.booking.service;

import com.travel.booking.client.FlightClient;
import com.travel.booking.client.HotelClient;
import com.travel.booking.dto.*;
import com.travel.booking.entity.Booking;
import com.travel.booking.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;
    private final FlightClient flightClient;
    private final HotelClient hotelClient;
    private final WebClient webClient;

    @Value("${user.service.url}")
    private String userServiceUrl;

    @Value("${payment.service.url}")
    private String paymentServiceUrl;

    @Value("${notification.service.url}")
    private String notificationServiceUrl;

    public BookingResponse createBooking(BookingRequest request) {
        try {
            // Step 1: Validate user via WebClient
            System.out.println("Step 1: Validating user via WebClient...");
            UserResponse user = validateUser(request.getUserId());
            if (!user.isActive()) {
                throw new RuntimeException("User is not active");
            }
            System.out.println("✓ User validated: " + user.getName());

            // Step 2: Check flight availability via Feign Client
            System.out.println("\nStep 2: Checking flight via Feign Client...");
            FlightResponse flight = flightClient.getFlightById(request.getFlightId());
            if (!flight.isAvailable()) {
                throw new RuntimeException("Flight not available");
            }
            System.out.println("✓ Flight available: " + flight.getFlightNumber());

            // Step 3: Check hotel availability via Feign Client
            System.out.println("\nStep 3: Checking hotel via Feign Client...");
            HotelResponse hotel = hotelClient.getHotelById(request.getHotelId());
            if (!hotel.isAvailable()) {
                throw new RuntimeException("Hotel not available");
            }
            System.out.println("✓ Hotel available: " + hotel.getName());

            // Step 4: Calculate total cost
            Double totalCost = flight.getPrice() + hotel.getPricePerNight();
            System.out.println("\nStep 4: Total cost calculated: $" + totalCost);

            // Step 5: Create booking with PENDING status
            System.out.println("\nStep 5: Creating PENDING booking...");
            Booking booking = new Booking();
            booking.setUserId(request.getUserId());
            booking.setFlightId(request.getFlightId());
            booking.setHotelId(request.getHotelId());
            booking.setTravelDate(LocalDate.parse(request.getTravelDate()));
            booking.setTotalCost(totalCost);
            booking.setStatus("PENDING");
            booking.setCreatedAt(LocalDateTime.now());
            booking.setUpdatedAt(LocalDateTime.now());
            booking = bookingRepository.save(booking);
            System.out.println("✓ Booking created with ID: " + booking.getId());

            // Step 6: Process payment via WebClient
            System.out.println("\nStep 6: Processing payment via WebClient...");
            processPayment(booking.getId(), totalCost);
            System.out.println("✓ Payment initiated");

            // Note: Booking will be confirmed by Payment Service callback
            // Step 7: Send notification via WebClient
            System.out.println("\nStep 7: Sending notification via WebClient...");
            sendNotification(user.getEmail(), booking.getId());
            System.out.println("✓ Notification sent");

            return new BookingResponse(
                    booking.getId(),
                    booking.getUserId(),
                    booking.getFlightId(),
                    booking.getHotelId(),
                    booking.getTravelDate().toString(),
                    booking.getTotalCost(),
                    "PENDING",
                    "Booking created successfully. Payment processing..."
            );

        } catch (Exception e) {
            System.err.println("✗ Booking failed: " + e.getMessage());
            throw new RuntimeException("Booking failed: " + e.getMessage());
        }
    }

    private UserResponse validateUser(Long userId) {
        return webClient.get()
                .uri(userServiceUrl + "/api/users/" + userId)
                .retrieve()
                .bodyToMono(UserResponse.class)
                .block();
    }

    private void processPayment(Long bookingId, Double amount) {
        PaymentRequest paymentRequest = new PaymentRequest(bookingId, amount, "CREDIT_CARD");
        
        webClient.post()
                .uri(paymentServiceUrl + "/api/payments/process")
                .bodyValue(paymentRequest)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }

    private void sendNotification(String email, Long bookingId) {
        NotificationRequest notificationRequest = new NotificationRequest(
                email,
                "Your booking #" + bookingId + " has been created successfully!",
                "BOOKING_CONFIRMATION"
        );
        
        webClient.post()
                .uri(notificationServiceUrl + "/api/notifications/send")
                .bodyValue(notificationRequest)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }

    public BookingResponse confirmBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        booking.setStatus("CONFIRMED");
        booking.setUpdatedAt(LocalDateTime.now());
        booking = bookingRepository.save(booking);

        System.out.println("✓ Booking #" + bookingId + " CONFIRMED");

        return new BookingResponse(
                booking.getId(),
                booking.getUserId(),
                booking.getFlightId(),
                booking.getHotelId(),
                booking.getTravelDate().toString(),
                booking.getTotalCost(),
                booking.getStatus(),
                "Booking confirmed successfully"
        );
    }

    public BookingResponse getBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        return new BookingResponse(
                booking.getId(),
                booking.getUserId(),
                booking.getFlightId(),
                booking.getHotelId(),
                booking.getTravelDate().toString(),
                booking.getTotalCost(),
                booking.getStatus(),
                "Booking retrieved successfully"
        );
    }
}
