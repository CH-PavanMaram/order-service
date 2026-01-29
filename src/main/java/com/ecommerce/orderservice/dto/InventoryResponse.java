package com.ecommerce.orderservice.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class InventoryResponse {
    private String productId;
    private Integer quantity;
    private BigDecimal price;
}
