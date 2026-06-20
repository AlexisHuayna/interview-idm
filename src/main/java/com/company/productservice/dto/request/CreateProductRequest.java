package com.company.productservice.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Request payload to create a new product")
public record CreateProductRequest(

        @NotBlank(message = "Product name is required")
        @Size(min = 3, message = "Product name must be at least 3 characters")
        @Schema(description = "Product name", example = "Wireless Mouse")
        String name,

        @Size(max = 500, message = "Description must not exceed 500 characters")
        @Schema(description = "Product description", example = "Ergonomic wireless mouse")
        String description,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than zero")
        @Schema(description = "Product price", example = "29.99")
        BigDecimal price,

        @NotNull(message = "Stock is required")
        @Min(value = 0, message = "Stock must be greater than or equal to zero")
        @Schema(description = "Available stock quantity", example = "100")
        Integer stock
) {
}
