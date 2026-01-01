package com.batchp.domain.order.order.service;

import com.batchp.domain.order.order.entity.Order;
import com.batchp.domain.order.order.entity.OrderStatus;
import com.batchp.domain.order.order.repository.MySqlLockRepository;
import com.batchp.domain.order.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderBatchService {
    private final OrderRepository orderRepository;
    private final MySqlLockRepository lockRepository;

    @Transactional
    public void runDailyBatchAt14() {
        Integer locked = lockRepository.getLock("daily_order_batch", 0);
        if (locked == null || locked != 1) {
            //락 획득 실패
            return;
        }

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
            lockRepository.releaseLock("daily_order_batch");
        }

    }

}
