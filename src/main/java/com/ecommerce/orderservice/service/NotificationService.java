package com.ecommerce.orderservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationService {
    
    @Async
    public void sendOrderConfirmation(String orderId, String userId) {
        log.info("Sending order confirmation for order: {} to user: {}", 
            orderId, userId);
        try {
            Thread.sleep(2000);
            log.info("Order confirmation sent successfully");
        } catch (InterruptedException e) {
            log.error("Failed to send notification", e);
            Thread.currentThread().interrupt();
        }
    }
}
