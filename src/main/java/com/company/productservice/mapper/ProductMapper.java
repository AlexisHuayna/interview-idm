package com.company.productservice.mapper;

import com.company.productservice.dto.request.CreateProductRequest;
import com.company.productservice.dto.request.UpdateProductRequest;
import com.company.productservice.dto.response.ProductResponse;
import com.company.productservice.model.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    ProductResponse toResponse(Product product);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Product toEntity(CreateProductRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntity(@MappingTarget Product product, UpdateProductRequest request);
}
