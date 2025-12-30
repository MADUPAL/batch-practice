package com.batchp.domain.order.order.dto;

import com.batchp.domain.order.order.entity.Order;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class OrderDetailDto {
    private Long orderId;
    private String status;
    private LocalDateTime orderDate;
    private List<OrderLineDto> items;
    private int totalPrice;

    @Getter
    @Builder
    public static class OrderLineDto {
        private Long itemId;
        private String itemName;
        private int orderPrice;
        private int count;
    }

    public static OrderDetailDto from(Order order) {
        return OrderDetailDto.builder()
                .orderId(order.getId())
                .status(order.getStatus().name())
                .orderDate(order.getCreateDate())
                .totalPrice(order.getTotalPrice())
                .items(order.getOrderItems().stream()
                        .map(oi -> OrderLineDto.builder()
                                .itemId(oi.getItem().getId())
                                .itemName(oi.getItem().getItemName())
                                .orderPrice(oi.getOrderPrice())
                                .count(oi.getCount())
                                .build())
                        .toList())
                .build();
    }
}