package com.batchp.domain.order.orderItem.dto;

import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class OrderItemRequest {
    @Positive
    private Long itemId;

    @Positive
    private int count;
}
