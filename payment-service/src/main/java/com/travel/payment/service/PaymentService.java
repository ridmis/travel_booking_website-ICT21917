package com.travel.payment.service;

import com.travel.payment.dto.BookingConfirmRequest;
import com.travel.payment.dto.PaymentRequest;
import com.travel.payment.dto.PaymentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Random;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final WebClient webClient;
    private final Random random = new Random();

    public PaymentResponse processPayment(PaymentRequest request) {
        // Simulate payment processing
        Long paymentId = random.nextLong(1000, 9999);
        boolean success = true; // Simulate successful payment
        
        System.out.println("=== PAYMENT PROCESSING ===");
        System.out.println("Booking ID: " + request.getBookingId());
        System.out.println("Amount: $" + request.getAmount());
        System.out.println("Method: " + request.getPaymentMethod());
        System.out.println("Payment ID: " + paymentId);
        System.out.println("Status: " + (success ? "SUCCESS" : "FAILED"));
        System.out.println("=========================");

        if (success) {
            // Call Booking Service to confirm booking using WebClient
            confirmBooking(request.getBookingId());
            
            return new PaymentResponse(
                paymentId,
                request.getBookingId(),
                "SUCCESS",
                "Payment processed successfully"
            );
        } else {
            return new PaymentResponse(
                paymentId,
                request.getBookingId(),
                "FAILED",
                "Payment processing failed"
            );
        }
    }

    private void confirmBooking(Long bookingId) {
        try {
            BookingConfirmRequest confirmRequest = new BookingConfirmRequest(bookingId, "CONFIRMED");
            
            webClient.put()
                    .uri("http://localhost:8084/api/bookings/" + bookingId + "/confirm")
                    .bodyValue(confirmRequest)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            
            System.out.println("Booking confirmed via WebClient: " + bookingId);
        } catch (Exception e) {
            System.err.println("Failed to confirm booking: " + e.getMessage());
        }
    }
}
