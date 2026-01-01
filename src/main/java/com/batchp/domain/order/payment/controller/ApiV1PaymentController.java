package com.batchp.domain.order.payment.controller;

import com.batchp.domain.order.payment.dto.PaymentConfirmResBody;
import com.batchp.domain.order.payment.service.PaymentService;
import com.batchp.global.resultData.ResultData;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Validated
public class ApiV1PaymentController {

    private final PaymentService paymentService;

    public record PaymentConfirmReqBody(
            @NotBlank String paymentKey,
            @NotBlank String orderId,
            @Positive int amount
    ) {}

    @PostMapping("/confirm")
    public ResultData<PaymentConfirmResBody> confirm(@RequestBody PaymentConfirmReqBody reqBody) {
        PaymentConfirmResBody res = paymentService.confirm(reqBody.paymentKey(), reqBody.orderId(), reqBody.amount());

        return new ResultData<>(
                "200-1",
                "결제가 승인되었습니다.",
                res
        );
    }
}