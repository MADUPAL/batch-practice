package com.batchp.domain.order.order.entity;

public enum OrderStatus {
    PENDING,     // 주문 접수(배치 전)
    PROCESSING,  // 배치가 집어서 처리 중
    COMPLETED,   // 처리 완료
    CANCEL,
    PAID
}
