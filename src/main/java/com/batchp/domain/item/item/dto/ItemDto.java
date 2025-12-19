package com.batchp.domain.item.item.dto;


import com.batchp.domain.item.item.entity.Item;

import java.time.LocalDateTime;

public record ItemDto(
        long id,
        LocalDateTime createDate,
        LocalDateTime modifyDate,
        String itemName,
        int price,
        int stockQuantity
) {
    public ItemDto(Item item) {
        this(
                item.getId(),
                item.getCreateDate(),
                item.getModifyDate(),
                item.getItemName(),
                item.getPrice(),
                item.getStockQuantity()
        );
    }
}
