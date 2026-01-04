package com.batchp.domain.order.payment.entity;

import com.batchp.domain.order.order.entity.Order;
import com.batchp.global.jpa.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Table(
        name = "payments",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_payments_payment_key", columnNames = "paymentKey")
        }//@Column(unique=true)는 jpa가 제약조건이름을 만들어줌, 위 코드는 개발자가 유니크 제약조건 이름을 정해줄 수 있음
)
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    private Order order;

    @Column(nullable=false, length=200)
    private String paymentKey; // 토스 paymentKey

    @Column(nullable=false, length=64)
    private String tossOrderId;

    @Column(nullable = false)
    private long amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status; // READY, APPROVED, FAILED

    public static Payment createPayment(Order order, String paymentKey, String tossOrderId, long amount) {
        Payment p = new Payment();

        p.order = order;
        p.paymentKey = paymentKey;
        p.tossOrderId = tossOrderId;
        p.amount = amount;
        p.status = PaymentStatus.READY;

        return p;
    }

    public void approve() {
        this.status = PaymentStatus.APPROVED;
    }

    public void fail() {
        this.status = PaymentStatus.FAILED;
    }
}

