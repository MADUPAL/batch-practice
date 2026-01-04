package com.batchp.domain.order.order.repository;

import com.batchp.domain.order.order.entity.Order;
import com.batchp.domain.order.order.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findAllByMemberIdAndStatusInOrderByIdDesc(long memberId, List<OrderStatus> statuses);

    List<Order> findAllByMemberIdOrderByIdDesc(long memberId);

    @Query("""
        select distinct o from Order o
        join fetch o.orderItems oi
        join fetch oi.item i
        where o.id = :orderId
          and o.member.id = :memberId
    """)
    Optional<Order> findMyOrderDetail(Long memberId, Long orderId);

    @Query("""
        select distinct o from Order o
        join fetch o.orderItems oi
        join fetch oi.item i
        where o.id = :orderId
    """)
    Optional<Order> findOrderDetail(Long orderId);

    @Modifying
    @Query("""
        update Order o
        set o.status = :processing
        where o.status = :paid
          and o.createDate >= :start
          and o.createDate < :end
    """)
    int claimOrders(@Param("paid") OrderStatus paid,
                    @Param("processing") OrderStatus processing,
                    @Param("start") LocalDateTime start,
                    @Param("end") LocalDateTime end);

    //30분 지나도록 결제 안되면 자동으로 취소
    //CREATE INDEX idx_orders_status_createdate ON orders(status, create_date);
    @Modifying
    @Query("""
    update Order o
    set o.status = :cancel
    where o.status = :pending
      and o.createDate < :expiredBefore
""")
    int expirePendingOrders(
            @Param("pending") OrderStatus pending,
            @Param("cancel") OrderStatus cancel,
            @Param("expiredBefore") LocalDateTime expiredBefore
    );

    List<Order> findByStatusAndCreateDateGreaterThanEqualAndCreateDateLessThan(
            OrderStatus status, LocalDateTime start, LocalDateTime end
    );

    Optional<Order> findByIdAndMemberId(long orderId, long memberId);

    List<Order> findAllByMemberId(long memberId);

    //payment
    Optional<Order> findByTossOrderId(String tossOrderId);

    //for test
    Optional<Order> findTopByMemberIdOrderByIdDesc(long memberId);
}
