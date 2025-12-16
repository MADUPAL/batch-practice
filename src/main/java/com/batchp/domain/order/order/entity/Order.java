package com.batchp.domain.order.order.entity;

import com.batchp.domain.member.member.entity.Member;
import com.batchp.domain.order.orderItem.entity.OrderItem;
import com.batchp.global.jpa.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Table(name = "orders")
@Entity
@Getter
@NoArgsConstructor
public class Order extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    private Member member;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> orderItems = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    private String receiverEmail;
    private String shippingAddress;
    private String shippingZipcode;

    @Column(length = 36)
    private String guestId; //UUID.toString()

}
