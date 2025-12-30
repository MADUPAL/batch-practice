package com.batchp.domain.order.orderItem.entity;

import com.batchp.domain.item.item.entity.Item;
import com.batchp.domain.order.order.entity.Order;
import com.batchp.global.jpa.entity.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderItem extends BaseEntity {

    private int orderPrice;
    private int count;

    @ManyToOne(fetch = FetchType.LAZY)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    private Item item;

    public static OrderItem createOrderItem(Item item, int price, int count) {
        OrderItem oi = new OrderItem();
        oi.orderPrice = price;
        oi.count = count;
        oi.item = item;
        item.removeStock(count);

        return oi;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public void cancel() {
        getItem().addStock(count);
    }

    public int getTotalPrice() {
        return getOrderPrice() * getCount();
    }
}
