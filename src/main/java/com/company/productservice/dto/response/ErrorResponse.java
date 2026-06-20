package com.company.productservice.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Standard error response")
public record ErrorResponse(

        @Schema(description = "Timestamp when the error occurred", example = "2026-06-19T12:00:00")
        LocalDateTime timestamp,

        @Schema(description = "HTTP status code", example = "404")
        int status,

        @Schema(description = "Error summary", example = "Product not found")
        String error,

        @Schema(description = "Detailed error message", example = "Product with id 10 does not exist")
        String message,

        @Schema(description = "Request path", example = "/api/v1/products/10")
        String path
) {
}
