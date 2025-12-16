package com.batchp.domain.product.product.dto;

import com.batchp.domain.product.product.entity.Product;

import java.time.LocalDateTime;

public record ProductDto(
        long id,
        LocalDateTime createDate,
        LocalDateTime modifyDate,
        String productName,
        int price
) {
    public ProductDto(Product product) {
        this(
                product.getId(),
                product.getCreateDate(),
                product.getModifyDate(),
                product.getProductName(),
                product.getPrice()
        );
    }
}
