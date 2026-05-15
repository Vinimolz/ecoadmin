package com.vinicius.ecoadmin.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateOrderDTO (
        @NotNull(message = "User ID is required")
        Long userId,
        @NotNull(message = "List of order items is required")
        List<CreateOrderItemDTO> orderItems
){}
