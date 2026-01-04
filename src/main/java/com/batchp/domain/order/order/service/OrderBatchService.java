package com.batchp.domain.order.order.service;

import com.batchp.domain.order.order.entity.Order;
import com.batchp.domain.order.order.entity.OrderStatus;
import com.batchp.domain.order.order.repository.MySqlLockRepositoryImpl;
import com.batchp.domain.order.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderBatchService {
    private final OrderRepository orderRepository;
    private final MySqlLockRepositoryImpl lockRepository;

    @Transactional
    public void runDailyBatchAt14() {
        if (!lockRepository.tryLock("daily_order_batch", 0)) return;

        //락 획득 성공 시 실행
        try {
            //window 계산
            LocalDateTime end = LocalDate.now().atTime(14, 0);
            LocalDateTime start = end.minusDays(1);

            //Claim
            orderRepository.claimOrders(
                    OrderStatus.PAID,
                    OrderStatus.PROCESSING,
                    start,
                    end
            );

            //Claim 된 Orders조회
            List<Order> targets = orderRepository.findByStatusAndCreateDateGreaterThanEqualAndCreateDateLessThan(
                    OrderStatus.PROCESSING, start, end
            );

            //Process
            for (Order target : targets) {
                target.complete();
            }
        } finally {
            //락 반납
            lockRepository.unlock("daily_order_batch");
        }
    }

    @Transactional
    public int expirePendingOrders(int minutes) {
        if (!lockRepository.tryLock("expire_pending_orders", 0)) {
            log.debug("expirePendingOrders skipped: lock not acquired");
            return 0;
        }


        try {
            LocalDateTime expiredBefore = LocalDateTime.now().minusMinutes(minutes);
            return orderRepository.expirePendingOrders(
                    OrderStatus.PENDING,
                    OrderStatus.CANCEL,
                    expiredBefore
            );
        } finally {
            lockRepository.unlock("expire_pending_orders");
        }
    }

}
