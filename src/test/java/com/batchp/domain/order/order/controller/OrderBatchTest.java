package com.batchp.domain.order.order.controller;

import com.batchp.domain.order.order.repository.OrderRepository;
import com.batchp.domain.order.order.service.OrderBatchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class OrderBatchTest {

    @Autowired
    OrderBatchService batchService;

    @Autowired
    OrderRepository orderRepository;
    
    @Test
    public void 배치_실행시_PENDING_주문이_처리된다() throws Exception {
        //given
        
        //when
        
        //then
    }
}
