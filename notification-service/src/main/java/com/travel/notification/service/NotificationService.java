package com.travel.notification.service;

import com.travel.notification.dto.NotificationRequest;
import com.travel.notification.dto.NotificationResponse;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    
    public NotificationResponse sendNotification(NotificationRequest request) {
        // Simulate sending notification
        System.out.println("=== NOTIFICATION SENT ===");
        System.out.println("To: " + request.getEmail());
        System.out.println("Type: " + request.getType());
        System.out.println("Message: " + request.getMessage());
        System.out.println("========================");
        
        return new NotificationResponse(true, "Notification sent successfully to " + request.getEmail());
    }
}
