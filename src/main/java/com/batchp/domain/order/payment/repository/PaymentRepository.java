package com.batchp.domain.order.payment.repository;

import com.batchp.domain.order.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByTossOrderId(String tossOrderId);
    Optional<Payment> findByPaymentKey(String paymentKey);
}
