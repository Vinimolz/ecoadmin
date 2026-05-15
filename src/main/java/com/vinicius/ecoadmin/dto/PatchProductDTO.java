package com.vinicius.ecoadmin.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record PatchProductDTO(
        @Size(min = 1, message = "Name cannot be empty")
        String name,
        @DecimalMin(value = "0.0", inclusive = false, message = "Price must be positive")
        BigDecimal currentPrice,
        @Min(value = 0, message = "Stock cannot be negative")
        Integer quantityInStock
) {}
