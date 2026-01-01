package com.batchp.domain.order.order.service;

import com.batchp.domain.item.item.entity.Item;
import com.batchp.domain.item.item.repository.ItemRepository;
import com.batchp.domain.member.member.entity.Member;
import com.batchp.domain.member.member.repository.MemberRepository;
import com.batchp.domain.order.order.dto.OrderDetailDto;
import com.batchp.domain.order.order.dto.OrderPaymentResponse;
import com.batchp.domain.order.order.dto.OrderSummaryDto;
import com.batchp.domain.order.order.entity.Order;
import com.batchp.domain.order.order.entity.OrderStatus;
import com.batchp.domain.order.order.exception.ForbiddenException;
import com.batchp.domain.order.order.repository.OrderRepository;
import com.batchp.domain.order.orderItem.dto.OrderItemRequest;
import com.batchp.domain.order.orderItem.entity.OrderItem;
import com.batchp.global.globalException.ResourceNotFoundException;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {
    private final OrderRepository orderRepository;
    private final MemberRepository memberRepository;
    private final ItemRepository itemRepository;


    public List<OrderSummaryDto> getMyOrders(long memberId) {
        if(!memberRepository.existsById(memberId))
            throw new ResourceNotFoundException("%d번 회원이 없습니다.".formatted(memberId));

        //PENDING은 제외함
        return orderRepository.findAllByMemberIdAndStatusInOrderByIdDesc(
                        memberId,
                        List.of(OrderStatus.PAID, OrderStatus.PROCESSING, OrderStatus.COMPLETED, OrderStatus.CANCEL)
                )
                .stream()
                .map(OrderSummaryDto::from)
                .toList();
    }

    public OrderDetailDto getMyOrderDetail(long memberId, long orderId) {
        Order order = orderRepository.findMyOrderDetail(memberId, orderId)
                .orElseThrow(() -> new ResourceNotFoundException("주문을 찾을 수 없습니다."));
        return OrderDetailDto.from(order);
    }

    public OrderPaymentResponse getMyOrderPayInfo(long memberId, long orderId) {
        Order order = orderRepository.findByIdAndMemberId(orderId, memberId)
                .orElseThrow(() -> new ResourceNotFoundException("주문을 찾을 수 없습니다."));
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("결제 가능한 주문 상태가 아닙니다. 현재 상태: " + order.getStatus());
        }
        return OrderPaymentResponse.from(order);
    }

    @Transactional
    public OrderSummaryDto create(long memberId, List<OrderItemRequest> oi) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("%d번 회원이 없습니다.".formatted(memberId)));

        /*//상품 개수만큼 쿼리를 날리게됨
        List<OrderItem> orderItems = oi.stream()
                .map(it -> {
                    Item item = itemRepository.findById(it.getItemId())
                            .orElseThrow(() -> new ResourceNotFoundException("%d번 아이템이 없습니다.".formatted(it.getItemId())));
                    return OrderItem.createOrderItem(item, item.getPrice(), it.getCount());
                })
                .toList();

        Order order = Order.createOrder(member, orderItems);
        orderRepository.save(order);*/

        //itemId모아서
        List<Long> itemIds = oi.stream().map(OrderItemRequest::getItemId).distinct().toList();
        //한번에 가져오기
        List<Item> items = itemRepository.findAllById(itemIds);

        if (itemIds.size() != items.size()) {
            throw new ResourceNotFoundException("요청한 상품 중 존재하지 않는 상품이 있습니다.");
        }

        Map<Long, Item> itemMap = items.stream().collect(Collectors.toMap(Item::getId, x -> x));

        List<OrderItem> orderItems = oi.stream()
                .map(req -> {
                    Item item = itemMap.get(req.getItemId());
                    return OrderItem.createOrderItem(item, item.getPrice(), req.getCount());
                })
                .toList();
        Order order = Order.createOrder(member, orderItems);
        Order saved = orderRepository.save(order);

        return OrderSummaryDto.from(saved);
    }

    @Transactional
    public void cancelMyOrder(Long actorId, Long orderId) {
        Order order = orderRepository.findByIdAndMemberId(orderId, actorId)
                .orElseThrow(()->new ResourceNotFoundException("주문을 찾을 수 없습니다."));

        order.cancel();
    }

}
