package com.batchp.domain.order.payment.dto;

public record PaymentConfirmResBody(
            long orderId,
            String tossOrderId,
            String paymentKey,
            String tossStatus,
            String approvedAt
    ) {}