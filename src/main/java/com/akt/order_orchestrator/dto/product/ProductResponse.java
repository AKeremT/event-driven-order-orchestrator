package com.akt.order_orchestrator.dto.product;

import com.akt.order_orchestrator.model.entity.Product;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProductResponse(

        UUID id,
        String sku,
        String name,
        String category,
        BigDecimal price,
        Integer availableStock,
        Integer reservedStock,
        Instant createdAt,
        Instant updatedAt
) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                product.getAvailableStock(),
                product.getReservedStock(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
