package com.company.productservice.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Product response payload")
public record ProductResponse(

        @Schema(description = "Product identifier", example = "1")
        Long id,

        @Schema(description = "Product name", example = "Wireless Mouse")
        String name,

        @Schema(description = "Product description", example = "Ergonomic wireless mouse")
        String description,

        @Schema(description = "Product price", example = "29.99")
        BigDecimal price,

        @Schema(description = "Available stock quantity", example = "150")
        Integer stock,

        @Schema(description = "Creation timestamp", example = "2026-06-19T12:00:00")
        LocalDateTime createdAt
) {
}
