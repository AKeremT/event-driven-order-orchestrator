package com.akt.order_orchestrator.dto.product;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateProductRequest(

        @NotBlank String sku,
        @NotBlank String name,
        @NotBlank String category,
        @NotNull @Positive BigDecimal price,
        @NotNull @Min(0) Integer availableStock
        ) {
}
