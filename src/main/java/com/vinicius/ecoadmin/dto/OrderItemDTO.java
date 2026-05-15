package com.vinicius.ecoadmin.dto;

import java.math.BigDecimal;

public record OrderItemDTO (
        Long id,
        String itemName,
        Integer quantity,
        BigDecimal priceAtPurchase
){}
