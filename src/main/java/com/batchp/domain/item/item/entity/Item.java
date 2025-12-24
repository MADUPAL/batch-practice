package com.batchp.domain.item.item.entity;

import com.batchp.domain.item.item.exception.NotEnoughStockException;
import com.batchp.global.jpa.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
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
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Item extends BaseEntity {

    @Column(unique = true)
    private String itemName;
    private int price;
    private int stockQuantity;

    private boolean deleted;
    private LocalDateTime deleteDate;

    public static Item createItem(String itemName, int price, int stockQuantity) {
        Item item = new Item();
        item.itemName = itemName;
        item.price = price;
        item.stockQuantity = stockQuantity;
        item.deleted = false;
        item.deleteDate = null;

        return item;
    }

    public void modify(String itemName, int price, int stockQuantity) {
        this.itemName = itemName;
        this.price = price;
        this.stockQuantity = stockQuantity;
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
