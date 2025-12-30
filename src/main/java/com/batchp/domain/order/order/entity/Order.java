package com.batchp.domain.order.order.entity;

import com.batchp.domain.member.member.entity.Member;
import com.batchp.domain.order.orderItem.entity.OrderItem;
import com.batchp.global.jpa.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Table(name = "orders")
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    private Member member;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> orderItems = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private OrderStatus status;


    private void addMember(Member member) {
        this.member = member;
        member.getOrders().add(this);
    }
    private void addOrderItem(OrderItem orderItem) {
        orderItems.add(orderItem);
        orderItem.setOrder(this);
    }

    public static Order createOrder(
            Member member,
            List<OrderItem> orderItems
    ) {
        Order order = new Order();
        order.addMember(member);

        order.status = OrderStatus.PENDING;

        for (OrderItem orderItem : orderItems) {
            order.addOrderItem(orderItem);
        }

        return order;
    }

    /**
     * 주문 취소 로직
     */
    public void cancel() {
        if (status == OrderStatus.PROCESSING) {
            throw new IllegalStateException("주문 접수된 상품은 취소가 불가능합니다.");
        }
        status = OrderStatus.CANCEL;
        for (OrderItem orderItem : this.orderItems) {
            orderItem.cancel();
        }
    }

    /**
     * 가격 조회 로직
     */
    public int getTotalPrice() {
        int totalPrice = 0;
        for (OrderItem orderItem : this.orderItems) {
            totalPrice += orderItem.getTotalPrice();
        }
        return totalPrice;
    }

    public void startProcessing() {
        if(status != OrderStatus.PENDING)
            throw new IllegalStateException("보류중(PENDING)인 주문만 처리할 수 있습니다.");
        status = OrderStatus.PROCESSING;
    }
    public void complete() {
        if (status != OrderStatus.PROCESSING)
            throw new IllegalStateException("처리중(PROCESSING)인 주문만 완료할 수 있습니다.");
        status = OrderStatus.COMPLETED;
    }
}
