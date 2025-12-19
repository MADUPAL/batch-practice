package com.batchp.domain.item.item.entity;

import com.batchp.domain.item.item.exception.NotEnoughStockException;
import com.batchp.global.jpa.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class Item extends BaseEntity {
    @Column(unique = true)
    private String itemName;
    private int price;
    private int stockQuantity;

    public Item(String itemName, int price) {
        this.itemName = itemName;
        this.price = price;
    }

    public void modify(String itemName, int price) {
        this.itemName = itemName;
        this.price = price;
    }

    public void addStock(int quantity) {
        this.stockQuantity += quantity;
    }

    public void removeStock(int quantity) {
        int rest = this.stockQuantity - quantity;
        if (rest < 0)
            throw new NotEnoughStockException("재고가 부족합니다.");

        this.stockQuantity = rest;
    }
}
