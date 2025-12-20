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
    public static ItemDto from(Item i) {
        return new ItemDto(
                i.getId(),
                i.getCreateDate(),
                i.getModifyDate(),
                i.getItemName(),
                i.getPrice(),
                i.getStockQuantity()
        );
    }
}
