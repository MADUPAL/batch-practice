package com.batchp.domain.order.order.dto;

import com.batchp.domain.order.order.entity.Order;
import com.batchp.domain.order.order.entity.OrderStatus;

public record OrderPaymentResponse (
    String tossOrderId,
    long amount,
    OrderStatus status
) {
    public static OrderPaymentResponse from(Order o) {
        return new OrderPaymentResponse(
          o.getTossOrderId(),
          o.getTotalAmount(),
          o.getStatus()
        );
    }
}
