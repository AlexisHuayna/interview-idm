package com.company.productservice.controller;

import com.company.productservice.dto.request.CreateProductRequest;
import com.company.productservice.dto.request.UpdateProductRequest;
import com.company.productservice.dto.response.PagedProductResponse;
import com.company.productservice.dto.response.ProductResponse;
import com.company.productservice.handler.GlobalExceptionHandler;
import com.company.productservice.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@WebFluxTest(ProductController.class)
@Import(GlobalExceptionHandler.class)
class ProductControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private ProductService productService;

    private final ProductResponse productResponse = new ProductResponse(
            1L, "Wireless Mouse", "Ergonomic mouse", new BigDecimal("29.99"), 150,
            LocalDateTime.of(2026, 6, 19, 12, 0)
    );

    @Test
    @DisplayName("POST /api/v1/products should return 201 Created")
    void shouldCreateProduct() {
        CreateProductRequest request = new CreateProductRequest(
                "Wireless Mouse", "Ergonomic mouse", new BigDecimal("29.99"), 150
        );

        when(productService.create(any(CreateProductRequest.class))).thenReturn(Mono.just(productResponse));

        webTestClient.post()
                .uri("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.id").isEqualTo(1)
                .jsonPath("$.name").isEqualTo("Wireless Mouse");
    }

    @Test
    @DisplayName("POST /api/v1/products should return 400 for validation errors")
    void shouldReturnBadRequestOnCreateValidationError() {
        CreateProductRequest invalidRequest = new CreateProductRequest(
                "AB", "Description", new BigDecimal("29.99"), 150
        );

        webTestClient.post()
                .uri("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.error").isEqualTo("Validation error")
                .jsonPath("$.path").isEqualTo("/api/v1/products");
    }

    @Test
    @DisplayName("GET /api/v1/products should return 200 with paginated response")
    void shouldReturnPaginatedProducts() {
        PagedProductResponse pagedResponse = new PagedProductResponse(
                List.of(productResponse), 0, 10, 1L
        );

        when(productService.findAll(0, 10)).thenReturn(Mono.just(pagedResponse));

        webTestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/api/v1/products").queryParam("page", 0).queryParam("size", 10).build())
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.content[0].id").isEqualTo(1)
                .jsonPath("$.page").isEqualTo(0)
                .jsonPath("$.size").isEqualTo(10)
                .jsonPath("$.totalElements").isEqualTo(1);
    }

    @Test
    @DisplayName("GET /api/v1/products/{id} should return 200")
    void shouldReturnProductById() {
        when(productService.findById(1L)).thenReturn(Mono.just(productResponse));

        webTestClient.get()
                .uri("/api/v1/products/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(1)
                .jsonPath("$.name").isEqualTo("Wireless Mouse");
    }

    @Test
    @DisplayName("GET /api/v1/products/{id} should return 404 when not found")
    void shouldReturnNotFoundWhenProductDoesNotExist() {
        when(productService.findById(99L))
                .thenReturn(Mono.error(new com.company.productservice.exception.ProductNotFoundException(99L)));

        webTestClient.get()
                .uri("/api/v1/products/99")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.error").isEqualTo("Product not found")
                .jsonPath("$.message").isEqualTo("Product with id 99 does not exist");
    }

    @Test
    @DisplayName("PUT /api/v1/products/{id} should return 200")
    void shouldUpdateProduct() {
        UpdateProductRequest request = new UpdateProductRequest(
                "Wireless Mouse Pro", "Updated", new BigDecimal("34.99"), 80
        );
        ProductResponse updated = new ProductResponse(
                1L, "Wireless Mouse Pro", "Updated", new BigDecimal("34.99"), 80,
                LocalDateTime.of(2026, 6, 19, 12, 0)
        );

        when(productService.update(eq(1L), any(UpdateProductRequest.class))).thenReturn(Mono.just(updated));

        webTestClient.put()
                .uri("/api/v1/products/1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Wireless Mouse Pro");
    }

    @Test
    @DisplayName("DELETE /api/v1/products/{id} should return 204")
    void shouldDeleteProduct() {
        when(productService.delete(1L)).thenReturn(Mono.empty());

        webTestClient.delete()
                .uri("/api/v1/products/1")
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    @DisplayName("Should return 500 for unexpected errors")
    void shouldReturnInternalServerError() {
        when(productService.findById(1L)).thenReturn(Mono.error(new RuntimeException("Unexpected failure")));

        webTestClient.get()
                .uri("/api/v1/products/1")
                .exchange()
                .expectStatus().isEqualTo(500)
                .expectBody()
                .jsonPath("$.status").isEqualTo(500)
                .jsonPath("$.error").isEqualTo("Internal server error");
    }
}
