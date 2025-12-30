package com.batchp.domain.order.orderItem.dto;

import com.batchp.domain.order.orderItem.entity.OrderItem;

public record OrderItemDto(
        Long id,
        Long productId,
        String productName,
        int orderPrice,
        int count
) {
    public static OrderItemDto from(OrderItem oi) {
        return new OrderItemDto(
                oi.getId(),
                oi.getItem().getId(),
                oi.getItem().getItemName(),
                oi.getOrderPrice(),
                oi.getCount()
        );
    }
}