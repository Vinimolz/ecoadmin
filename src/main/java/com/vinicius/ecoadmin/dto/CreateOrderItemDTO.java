package com.vinicius.ecoadmin.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateOrderItemDTO(
        @NotBlank(message = "Item ID is required")
        Long itemId,
        @NotNull(message = "Item quantity is required")
        @Min(value = 0, message = "Quantity cannot be negative")
        Integer quantity
) {}
