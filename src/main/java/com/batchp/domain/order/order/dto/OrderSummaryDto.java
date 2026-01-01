package com.batchp.domain.order.order.dto;

import com.batchp.domain.order.order.entity.Order;
import com.batchp.domain.order.order.entity.OrderStatus;

import java.time.LocalDateTime;

public record OrderSummaryDto(
        long orderId,
        OrderStatus status,
        LocalDateTime orderDate,
        String tossOrderId,
        int totalPrice

) {
    public static OrderSummaryDto from(Order o) {
        return new OrderSummaryDto(
                o.getId(),
                o.getStatus(),
                o.getCreateDate(),
                o.getTossOrderId(),
                o.getTotalPrice()
        );
    }
}
