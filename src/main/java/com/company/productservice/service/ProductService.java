package com.company.productservice.service;

import com.company.productservice.dto.request.CreateProductRequest;
import com.company.productservice.dto.request.UpdateProductRequest;
import com.company.productservice.dto.response.PagedProductResponse;
import com.company.productservice.dto.response.ProductResponse;
import reactor.core.publisher.Mono;

public interface ProductService {

    Mono<ProductResponse> create(CreateProductRequest request);

    Mono<PagedProductResponse> findAll(int page, int size);

    Mono<ProductResponse> findById(Long id);

    Mono<ProductResponse> update(Long id, UpdateProductRequest request);

    Mono<Void> delete(Long id);
}
