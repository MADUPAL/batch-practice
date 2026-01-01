package com.batchp.domain.order.order.controller;

import com.batchp.domain.order.order.dto.OrderCreateRequest;
import com.batchp.domain.order.order.dto.OrderDetailDto;
import com.batchp.domain.order.order.dto.OrderPaymentResponse;
import com.batchp.domain.order.order.dto.OrderSummaryDto;
import com.batchp.domain.order.order.service.OrderService;
import com.batchp.global.resultData.ResultData;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class ApiV1OrderController {
    private final OrderService orderService;

    @PostMapping
    public ResultData<OrderSummaryDto> order(
            HttpServletRequest httpServletRequest,
            @Valid @RequestBody OrderCreateRequest req
    ) {
        Long actorId = (Long) httpServletRequest.getAttribute("userId");
        OrderSummaryDto orderSummaryDto = orderService.create(actorId, req.getOrderItems());

        return new ResultData<>(
                "201-1",
                "%d번 주문이 생성되었습니다".formatted(orderSummaryDto.orderId()),
                orderSummaryDto
        );
    }

    @DeleteMapping("/my/{orderId}/cancel")
    public ResultData<Long> cancelMyOrder(
            HttpServletRequest httpServletRequest,
            @PathVariable long orderId
    ) {
        Long actorId = (Long) httpServletRequest.getAttribute("userId");
        if (actorId == null) {
            return new ResultData<>("401-1", "로그인이 필요합니다.");
        }

        orderService.cancelMyOrder(actorId, orderId);

        return new ResultData<>(
                "200-1",
                "%d번 주문이 취소되었습니다".formatted(orderId),
                orderId
        );
    }

    @GetMapping("/my")
    public ResultData<List<OrderSummaryDto>> getMyOrders(HttpServletRequest httpServletRequest) {
        Long actorId = (Long) httpServletRequest.getAttribute("userId");
        if (actorId == null) {
            return new ResultData<>("401-1", "로그인이 필요합니다.");
        }
        List<OrderSummaryDto> myOrders = orderService.getMyOrders(actorId);
        return new ResultData<>(
                "200-1",
                "%d번 회원의 주문 내역".formatted(actorId),
                myOrders
        );
    }

    @GetMapping("/my/{orderId}")
    public ResultData<OrderDetailDto> getMyOrderDetail(
            HttpServletRequest httpServletRequest,
            @PathVariable long orderId
    ) {
        Long actorId = (Long) httpServletRequest.getAttribute("userId");
        if (actorId == null) {
            return new ResultData<>("401-1", "로그인이 필요합니다.");
        }
        OrderDetailDto dto = orderService.getMyOrderDetail(actorId, orderId);
        return new ResultData<>("200-1", "%d번 회원의 주문 상세".formatted(actorId), dto);
    }

    @GetMapping("/{orderId}/payInfo")
    public ResultData<OrderPaymentResponse> getPaymentInfo(
            HttpServletRequest httpServletRequest,
            @PathVariable long orderId
    ) {
        Long actorId = (Long) httpServletRequest.getAttribute("userId");
        if (actorId == null) {
            return new ResultData<>("401-1", "로그인이 필요합니다.");
        }

        OrderPaymentResponse myOrderPayInfo = orderService.getMyOrderPayInfo(actorId, orderId);

        return new ResultData<>("200-1", "%d번 회원의 결제 정보".formatted(actorId), myOrderPayInfo);

    }
}
