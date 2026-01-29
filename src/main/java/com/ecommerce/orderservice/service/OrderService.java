package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.client.InventoryClient;
import com.ecommerce.orderservice.client.PaymentClient;
import com.ecommerce.orderservice.dto.*;
import com.ecommerce.orderservice.entity.Order;
import com.ecommerce.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    private final PaymentClient paymentClient;
    private final NotificationService notificationService;
    
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        log.info("Creating order for user: {}", request.getUserId());
        
        // Check inventory
        InventoryResponse inventory = inventoryClient.checkInventory(
            request.getProductId()
        );
        
        if (inventory.getQuantity() < request.getQuantity()) {
            throw new RuntimeException("Insufficient inventory");
        }
        
        // Calculate total
        BigDecimal total = inventory.getPrice()
            .multiply(new BigDecimal(request.getQuantity()));
        
        // Process payment
        PaymentRequest paymentRequest = new PaymentRequest();
        paymentRequest.setUserId(request.getUserId());
        paymentRequest.setAmount(total);
        
        PaymentResponse payment = paymentClient.processPayment(paymentRequest);
        
        if (!"SUCCESS".equals(payment.getStatus())) {
            throw new RuntimeException("Payment failed");
        }
        
        // Reserve inventory
        inventoryClient.reserveInventory(
            request.getProductId(), 
            request.getQuantity()
        );
        
        // Save order
        Order order = new Order();
        order.setOrderId(UUID.randomUUID().toString());
        order.setUserId(request.getUserId());
        order.setProductId(request.getProductId());
        order.setQuantity(request.getQuantity());
        order.setTotalAmount(total);
        order.setStatus("CONFIRMED");
        order.setCreatedAt(LocalDateTime.now());
        order.setPaymentId(payment.getPaymentId());
        
        order = orderRepository.save(order);
        
        // Send notification
        notificationService.sendOrderConfirmation(
            order.getOrderId(), 
            request.getUserId()
        );
        
        log.info("Order created successfully: {}", order.getOrderId());
        
        return convertToResponse(order);
    }
    
    public OrderResponse getOrder(String orderId) {
        log.info("Fetching order: {}", orderId);
        Order order = orderRepository.findByOrderId(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found"));
        return convertToResponse(order);
    }
    
    private OrderResponse convertToResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setOrderId(order.getOrderId());
        response.setUserId(order.getUserId());
        response.setProductId(order.getProductId());
        response.setQuantity(order.getQuantity());
        response.setTotalAmount(order.getTotalAmount());
        response.setStatus(order.getStatus());
        response.setCreatedAt(order.getCreatedAt());
        return response;
    }
}
