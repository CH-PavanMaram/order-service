package com.ecommerce.orderservice.client;

import com.ecommerce.orderservice.dto.InventoryResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "inventory-service", url = "${inventory.service.url}")
public interface InventoryClient {
    
    @GetMapping("/api/inventory/{productId}")
    InventoryResponse checkInventory(@PathVariable String productId);
    
    @PostMapping("/api/inventory/{productId}/reserve")
    void reserveInventory(
        @PathVariable String productId, 
        @RequestParam Integer quantity
    );
}
