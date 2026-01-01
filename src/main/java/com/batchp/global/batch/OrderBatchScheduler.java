package com.batchp.global.batch;

import com.batchp.domain.order.order.service.OrderBatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderBatchScheduler {
    private final OrderBatchService orderBatchService;

    @Scheduled(cron = "0 0 14 * * *", zone = "Asia/Seoul")
    public void run() {
        orderBatchService.runDailyBatchAt14();
    }
}
