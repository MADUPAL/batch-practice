package com.batchp.domain.product.product.entity;

import com.batchp.global.jpa.entity.BaseEntity;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class Product extends BaseEntity {

    private String productName;
    private int price;
    private int stockQuantity;
}
