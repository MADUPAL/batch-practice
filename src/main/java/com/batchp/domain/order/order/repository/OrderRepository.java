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
    @Query("""
        select distinct o
        from Order o
        join fetch o.orderItems oi
        join fetch oi.item i
        where o.id = :orderId
    """)
    Optional<Order> findDetailById(long orderId);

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
