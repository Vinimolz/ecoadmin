package com.vinicius.ecoadmin.dto;

import java.math.BigDecimal;

public record ProductDTO(Long id,
                         String name,
                         BigDecimal currentPrice,
                         Integer quantityInStock) {
}
