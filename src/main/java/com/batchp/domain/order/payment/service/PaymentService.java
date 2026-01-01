package com.batchp.domain.order.payment.service;

import com.batchp.domain.order.order.entity.Order;
import com.batchp.domain.order.order.entity.OrderStatus;
import com.batchp.domain.order.order.repository.OrderRepository;
import com.batchp.domain.order.payment.dto.PaymentConfirmResBody;
import com.batchp.domain.order.payment.dto.TossConfirmRes;
import com.batchp.domain.order.payment.entity.Payment;
import com.batchp.domain.order.payment.entity.PaymentStatus;
import com.batchp.domain.order.payment.exception.AlreadyApprovedException;
import com.batchp.domain.order.payment.repository.PaymentRepository;
import com.batchp.global.globalException.ResourceNotFoundException;
import com.batchp.global.payment.TossPaymentsClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final TossPaymentsClient tossPaymentsClient;

    @Transactional
    public PaymentConfirmResBody confirm(String paymentKey, String tossOrderId, int amount) {
        // 1) 주문 조회 (tossOrderId로)
        Order order = orderRepository.findByTossOrderId(tossOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("주문을 찾을 수 없습니다."));

        // 2) 이미 결제된 주문이면 멱등 처리(그냥 성공 응답)
        if (order.getStatus() == OrderStatus.PAID
                || order.getStatus() == OrderStatus.PROCESSING
                || order.getStatus() == OrderStatus.COMPLETED) {

            // paymentKey로 승인된 결제가 있으면 그걸 반환
            return paymentRepository.findByPaymentKey(paymentKey)
                    .filter(p -> p.getStatus() == PaymentStatus.APPROVED)
                    .map(p -> new PaymentConfirmResBody(
                            order.getId(), order.getTossOrderId(), p.getPaymentKey(), "DONE", null
                    ))
                    .orElseThrow(() -> new IllegalStateException("이미 처리된 주문 상태입니다."));
        }

        // 3) 금액 검증 (서버 무결성)
        if (order.getTotalAmount() != amount) {
            throw new IllegalStateException("결제 금액이 일치하지 않습니다.");
        }

        // 4) paymentKey 멱등 처리: 이미 승인된 결제면 그대로 반환
        paymentRepository.findByPaymentKey(paymentKey).ifPresent(existing -> {
            if (existing.getStatus() == PaymentStatus.APPROVED) {
                throw new AlreadyApprovedException(existing); // 아래 커스텀 런타임 예외
            }
        });

        // 5) Payment READY 저장(또는 upsert)
        Payment payment = paymentRepository.findByPaymentKey(paymentKey)
                .orElseGet(() -> paymentRepository.save(Payment.createPayment(order, paymentKey, tossOrderId, amount)));

        // 6) 토스 결제 승인 호출
        TossConfirmRes tossRes = tossPaymentsClient.confirm(paymentKey, tossOrderId, amount);

        // 7) DB 확정
//        if(tossRes.status().equals("DONE")){}
        payment.approve();
        order.markPaid();

        return new PaymentConfirmResBody(
                order.getId(),
                order.getTossOrderId(),
                payment.getPaymentKey(),
                tossRes.status(),
                tossRes.approvedAt()
        );
    }
}