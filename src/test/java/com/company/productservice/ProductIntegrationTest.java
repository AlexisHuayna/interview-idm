package com.company.productservice;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest
@AutoConfigureWebTestClient
class ProductIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    @DisplayName("Should perform full CRUD lifecycle reactively")
    void shouldPerformFullCrudLifecycle() {
        String createPayload = """
                {
                  "name": "Integration Test Product",
                  "description": "Created during integration test",
                  "price": 19.99,
                  "stock": 25
                }
                """;

        webTestClient.post()
                .uri("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(createPayload)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isNumber()
                .jsonPath("$.name").isEqualTo("Integration Test Product");

        webTestClient.get()
                .uri("/api/v1/products?page=0&size=10")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content").isArray()
                .jsonPath("$.totalElements").isNumber();

        webTestClient.get()
                .uri("/api/v1/products/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(1);

        String updatePayload = """
                {
                  "name": "Updated Integration Product",
                  "description": "Updated during integration test",
                  "price": 24.99,
                  "stock": 20
                }
                """;

        webTestClient.put()
                .uri("/api/v1/products/2")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(updatePayload)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Updated Integration Product");

        webTestClient.delete()
                .uri("/api/v1/products/6")
                .exchange()
                .expectStatus().isNoContent();

        webTestClient.get()
                .uri("/api/v1/products/6")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("Should expose actuator health endpoint")
    void shouldExposeActuatorHealthEndpoint() {
        webTestClient.get()
                .uri("/actuator/health")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("UP");
    }
}
