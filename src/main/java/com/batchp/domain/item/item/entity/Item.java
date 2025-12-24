package com.batchp.domain.item.item.entity;

import com.batchp.domain.item.item.exception.NotEnoughStockException;
import com.batchp.global.jpa.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

//itemName + deleted=true
@Table(
        name = "item",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_item_item_name_deleted",
                        columnNames = {"item_name", "deleted"}
                )
        }
)
@Entity
@Getter
@NoArgsConstructor
public class Item extends BaseEntity {

    private String itemName;
    private int price;
    private int stockQuantity;

    private boolean deleted;
    private LocalDateTime deleteDate;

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

    public void delete() {
        if(deleted) return;
        deleted = true;
        /**
         * TODO: now(clock)으로 바꾸기
         */
        deleteDate = LocalDateTime.now();
        itemName = itemName + "_DELETED_" + getId();
    }
}
