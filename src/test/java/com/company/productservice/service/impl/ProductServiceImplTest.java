package com.company.productservice.service.impl;

import com.company.productservice.dto.request.CreateProductRequest;
import com.company.productservice.dto.request.UpdateProductRequest;
import com.company.productservice.dto.response.PagedProductResponse;
import com.company.productservice.dto.response.ProductResponse;
import com.company.productservice.exception.BusinessException;
import com.company.productservice.exception.ProductNotFoundException;
import com.company.productservice.exception.ValidationException;
import com.company.productservice.mapper.ProductMapper;
import com.company.productservice.model.Product;
import com.company.productservice.repository.ProductRepository;
import com.company.productservice.util.PaginationValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper productMapper;

    private final PaginationValidator paginationValidator = new PaginationValidator();

    private ProductServiceImpl productService;

    private Product product;
    private ProductResponse productResponse;
    private CreateProductRequest createRequest;
    private UpdateProductRequest updateRequest;

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl(productRepository, productMapper, paginationValidator);
        LocalDateTime createdAt = LocalDateTime.of(2026, 6, 19, 12, 0);
        product = new Product(1L, "Wireless Mouse", "Ergonomic mouse", new BigDecimal("29.99"), 150, createdAt);
        productResponse = new ProductResponse(1L, "Wireless Mouse", "Ergonomic mouse", new BigDecimal("29.99"), 150, createdAt);
        createRequest = new CreateProductRequest("Wireless Mouse", "Ergonomic mouse", new BigDecimal("29.99"), 150);
        updateRequest = new UpdateProductRequest("Wireless Mouse Pro", "Updated mouse", new BigDecimal("34.99"), 80);
    }

    @Test
    @DisplayName("Should create product successfully")
    void shouldCreateProductSuccessfully() {
        when(productMapper.toEntity(createRequest)).thenReturn(new Product());
        when(productRepository.save(any(Product.class))).thenReturn(Mono.just(product));
        when(productMapper.toResponse(product)).thenReturn(productResponse);

        StepVerifier.create(productService.create(createRequest))
                .assertNext(response -> {
                    assertThat(response.id()).isEqualTo(1L);
                    assertThat(response.name()).isEqualTo("Wireless Mouse");
                })
                .verifyComplete();

        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Should map repository error on create")
    void shouldMapRepositoryErrorOnCreate() {
        when(productMapper.toEntity(createRequest)).thenReturn(new Product());
        when(productRepository.save(any(Product.class))).thenReturn(Mono.error(new RuntimeException("DB error")));

        StepVerifier.create(productService.create(createRequest))
                .expectError(BusinessException.class)
                .verify();
    }

    @Test
    @DisplayName("Should find all products with pagination")
    void shouldFindAllProductsWithPagination() {
        when(productRepository.count()).thenReturn(Mono.just(1L));
        when(productRepository.findAll()).thenReturn(Flux.just(product));
        when(productMapper.toResponse(product)).thenReturn(productResponse);

        StepVerifier.create(productService.findAll(0, 10))
                .assertNext(response -> {
                    assertThat(response.content()).hasSize(1);
                    assertThat(response.page()).isZero();
                    assertThat(response.size()).isEqualTo(10);
                    assertThat(response.totalElements()).isEqualTo(1L);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should fail pagination validation")
    void shouldFailPaginationValidation() {
        StepVerifier.create(productService.findAll(-1, 10))
                .expectError(ValidationException.class)
                .verify();

        verify(productRepository, never()).count();
    }

    @Test
    @DisplayName("Should find product by id")
    void shouldFindProductById() {
        when(productRepository.findById(1L)).thenReturn(Mono.just(product));
        when(productMapper.toResponse(product)).thenReturn(productResponse);

        StepVerifier.create(productService.findById(1L))
                .assertNext(response -> assertThat(response.id()).isEqualTo(1L))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException when product does not exist")
    void shouldThrowProductNotFoundExceptionWhenProductDoesNotExist() {
        when(productRepository.findById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(productService.findById(99L))
                .expectError(ProductNotFoundException.class)
                .verify();
    }

    @Test
    @DisplayName("Should update product successfully")
    void shouldUpdateProductSuccessfully() {
        Product updatedProduct = new Product(1L, "Wireless Mouse Pro", "Updated mouse",
                new BigDecimal("34.99"), 80, product.getCreatedAt());
        ProductResponse updatedResponse = new ProductResponse(1L, "Wireless Mouse Pro", "Updated mouse",
                new BigDecimal("34.99"), 80, product.getCreatedAt());

        when(productRepository.findById(1L)).thenReturn(Mono.just(product));
        when(productRepository.save(product)).thenReturn(Mono.just(updatedProduct));
        when(productMapper.toResponse(updatedProduct)).thenReturn(updatedResponse);

        StepVerifier.create(productService.update(1L, updateRequest))
                .assertNext(response -> assertThat(response.name()).isEqualTo("Wireless Mouse Pro"))
                .verifyComplete();

        verify(productMapper).updateEntity(product, updateRequest);
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException on update")
    void shouldThrowProductNotFoundExceptionOnUpdate() {
        when(productRepository.findById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(productService.update(99L, updateRequest))
                .expectError(ProductNotFoundException.class)
                .verify();
    }

    @Test
    @DisplayName("Should delete product successfully")
    void shouldDeleteProductSuccessfully() {
        when(productRepository.findById(1L)).thenReturn(Mono.just(product));
        when(productRepository.delete(product)).thenReturn(Mono.empty());

        StepVerifier.create(productService.delete(1L))
                .verifyComplete();

        verify(productRepository).delete(product);
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException on delete")
    void shouldThrowProductNotFoundExceptionOnDelete() {
        when(productRepository.findById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(productService.delete(99L))
                .expectError(ProductNotFoundException.class)
                .verify();
    }

    @Test
    @DisplayName("Should apply skip and take for pagination")
    void shouldApplySkipAndTakeForPagination() {
        Product secondProduct = new Product(2L, "Keyboard", "Mechanical", new BigDecimal("89.99"), 75,
                LocalDateTime.now());
        ProductResponse secondResponse = new ProductResponse(2L, "Keyboard", "Mechanical",
                new BigDecimal("89.99"), 75, secondProduct.getCreatedAt());

        when(productRepository.count()).thenReturn(Mono.just(2L));
        when(productRepository.findAll()).thenReturn(Flux.just(product, secondProduct));
        when(productMapper.toResponse(secondProduct)).thenReturn(secondResponse);

        StepVerifier.create(productService.findAll(1, 1))
                .assertNext(response -> {
                    assertThat(response.content()).containsExactly(secondResponse);
                    assertThat(response.totalElements()).isEqualTo(2L);
                })
                .verifyComplete();
    }
}
