package com.company.productservice.exception;

public class ProductNotFoundException extends BusinessException {

    private final Long productId;

    public ProductNotFoundException(Long productId) {
        super("Product with id " + productId + " does not exist");
        this.productId = productId;
    }

    public Long getProductId() {
        return productId;
    }
}
