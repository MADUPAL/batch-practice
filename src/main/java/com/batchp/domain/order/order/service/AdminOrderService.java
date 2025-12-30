package com.batchp.domain.order.order.service;

import com.batchp.domain.order.order.dto.OrderDetailDto;
import com.batchp.domain.order.order.dto.OrderSummaryDto;
import com.batchp.domain.order.order.entity.Order;
import com.batchp.domain.order.order.repository.OrderRepository;
import com.batchp.global.globalException.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminOrderService {
    private final OrderRepository orderRepository;

    public List<OrderSummaryDto> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(OrderSummaryDto::from)
                .toList();
    }

    public OrderDetailDto getOrderDetail(long orderId) {
        Order order = orderRepository.findOrderDetail(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("주문을 찾을 수 없습니다."));
        return OrderDetailDto.from(order);
    }
}
