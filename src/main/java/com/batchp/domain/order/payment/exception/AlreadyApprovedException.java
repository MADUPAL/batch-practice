package com.batchp.domain.order.payment.exception;

import com.batchp.domain.order.payment.entity.Payment;

public class AlreadyApprovedException extends RuntimeException {
    public AlreadyApprovedException(String message) {
        super(message);
    }

    public AlreadyApprovedException(String message, Throwable cause) {
        super(message, cause);
    }

    public AlreadyApprovedException(Throwable cause) {
        super(cause);
    }

    public AlreadyApprovedException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
    public AlreadyApprovedException(Payment p) {
        super("이미 승인된 결제입니다. paymentKey=" + p.getPaymentKey());
    }
}
