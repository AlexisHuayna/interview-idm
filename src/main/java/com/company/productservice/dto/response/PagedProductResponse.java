package com.company.productservice.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Paginated product response")
public record PagedProductResponse(

        @Schema(description = "List of products for the current page")
        List<ProductResponse> content,

        @Schema(description = "Current page number (0-based)", example = "0")
        int page,

        @Schema(description = "Page size", example = "10")
        int size,

        @Schema(description = "Total number of elements", example = "100")
        long totalElements
) {
}
