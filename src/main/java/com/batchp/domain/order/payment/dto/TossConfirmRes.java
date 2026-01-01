package com.batchp.domain.order.payment.dto;

public record TossConfirmRes(
        String paymentKey,
        String orderId,
        String status,
        String approvedAt,
        Integer totalAmount // 응답에 있을 수 있어서 optional
) {}