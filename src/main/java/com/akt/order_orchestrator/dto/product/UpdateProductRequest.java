package com.akt.order_orchestrator.dto.product;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record UpdateProductRequest(

        String name,
        String category,
        @Positive BigDecimal price,
        @Min(0) Integer availableStock
        ) {
}
