package com.company.productservice.service.impl;

import com.company.productservice.dto.request.CreateProductRequest;
import com.company.productservice.dto.request.UpdateProductRequest;
import com.company.productservice.dto.response.PagedProductResponse;
import com.company.productservice.dto.response.ProductResponse;
import com.company.productservice.exception.ProductNotFoundException;
import com.company.productservice.exception.ValidationException;
import com.company.productservice.mapper.ProductMapper;
import com.company.productservice.model.Product;
import com.company.productservice.repository.ProductRepository;
import com.company.productservice.service.ProductService;
import com.company.productservice.util.PaginationValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.function.Function;
import java.util.function.Predicate;

@Service
public class ProductServiceImpl implements ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final PaginationValidator paginationValidator;

    public ProductServiceImpl(ProductRepository productRepository,
                              ProductMapper productMapper,
                              PaginationValidator paginationValidator) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.paginationValidator = paginationValidator;
    }

    @Override
    public Mono<ProductResponse> create(CreateProductRequest request) {
        return Mono.just(request)
                .map(productMapper::toEntity)
                .map(enrichWithCreatedAt())
                .flatMap(productRepository::save)
                .map(productMapper::toResponse)
                .doOnSuccess(response -> log.info("Product created successfully with id {}", response.id()))
                .doOnError(error -> log.error("Error creating product: {}", error.getMessage()))
                .onErrorMap(this::mapToBusinessException);
    }

    @Override
    public Mono<PagedProductResponse> findAll(int page, int size) {
        return paginationValidator.validate(page, size)
                .then(Mono.defer(() -> productRepository.count()
                        .zipWith(fetchPage(page, size))
                        .map(tuple -> new PagedProductResponse(tuple.getT2(), page, size, tuple.getT1()))))
                .doOnSuccess(response -> log.info("Retrieved {} products for page {} with size {}",
                        response.content().size(), page, size))
                .onErrorMap(this::mapToBusinessException);
    }

    @Override
    public Mono<ProductResponse> findById(Long id) {
        return productRepository.findById(id)
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("Product not found with id {}", id);
                    return Mono.error(new ProductNotFoundException(id));
                }))
                .map(productMapper::toResponse)
                .onErrorMap(this::mapToBusinessException);
    }

    @Override
    public Mono<ProductResponse> update(Long id, UpdateProductRequest request) {
        return productRepository.findById(id)
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("Product not found for update with id {}", id);
                    return Mono.error(new ProductNotFoundException(id));
                }))
                .map(product -> applyUpdate(product, request))
                .flatMap(productRepository::save)
                .map(productMapper::toResponse)
                .doOnSuccess(response -> log.info("Product updated successfully with id {}", response.id()))
                .doOnError(error -> log.error("Error updating product with id {}: {}", id, error.getMessage()))
                .onErrorMap(this::mapToBusinessException);
    }

    @Override
    public Mono<Void> delete(Long id) {
        return productRepository.findById(id)
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("Product not found for deletion with id {}", id);
                    return Mono.error(new ProductNotFoundException(id));
                }))
                .flatMap(product -> productRepository.delete(product)
                        .doOnSuccess(unused -> log.info("Product deleted successfully with id {}", id)))
                .onErrorMap(this::mapToBusinessException);
    }

    private Mono<java.util.List<ProductResponse>> fetchPage(int page, int size) {
        long offset = (long) page * size;
        return productRepository.findAll()
                .skip(offset)
                .take(size)
                .map(productMapper::toResponse)
                .collectList();
    }

    private Product applyUpdate(Product product, UpdateProductRequest request) {
        productMapper.updateEntity(product, request);
        return product;
    }

    private Function<Product, Product> enrichWithCreatedAt() {
        return product -> {
            product.setCreatedAt(LocalDateTime.now());
            return product;
        };
    }

    private Throwable mapToBusinessException(Throwable throwable) {
        Predicate<Throwable> isKnownBusinessError = error ->
                error instanceof ProductNotFoundException || error instanceof ValidationException;

        return isKnownBusinessError.test(throwable)
                ? throwable
                : new com.company.productservice.exception.BusinessException("Unexpected error processing product", throwable);
    }
}
