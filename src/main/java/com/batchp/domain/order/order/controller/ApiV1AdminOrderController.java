package com.batchp.domain.order.order.controller;

import com.batchp.domain.order.order.service.AdminOrderService;
import com.batchp.domain.order.order.dto.OrderDetailDto;
import com.batchp.domain.order.order.dto.OrderSummaryDto;
import com.batchp.global.resultData.ResultData;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/orders")
@RequiredArgsConstructor
public class ApiV1AdminOrderController {
    private final AdminOrderService adminOrderService;

    @GetMapping
    public ResultData<List<OrderSummaryDto>> getAllOrders(HttpServletRequest request) {

        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equals(role)) return new ResultData<>("403-1", "권한이 없습니다.");
        List<OrderSummaryDto> allOrders = adminOrderService.getAllOrders();
        return new ResultData<>(
                "200-1",
                "관리자용 전체 주문 목록",
                allOrders
        );
    }

    @GetMapping("/{orderId}")
    public ResultData<OrderDetailDto> getOrderDetail(
            HttpServletRequest request,
            @PathVariable long orderId
    ) {
        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equals(role)) return new ResultData<>("403-1", "권한이 없습니다.");
        OrderDetailDto orderDetail = adminOrderService.getOrderDetail(orderId);

        return new ResultData<>(
                "200-1",
                "관리자용 주문 세부 정보",
                orderDetail
        );
    }

}
