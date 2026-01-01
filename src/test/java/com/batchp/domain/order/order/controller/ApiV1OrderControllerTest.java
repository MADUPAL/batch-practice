package com.batchp.domain.order.order.controller;

import com.batchp.domain.item.item.entity.Item;
import com.batchp.domain.item.item.repository.ItemRepository;
import com.batchp.domain.member.member.entity.Member;
import com.batchp.domain.member.member.repository.MemberRepository;
import com.batchp.domain.order.order.entity.Order;
import com.batchp.domain.order.order.repository.OrderRepository;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;


import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test")                         // 테스트 환경에서는 test 프로파일을 활성화합니다.
@SpringBootTest                                 // 스프링부트 테스트 클래스임을 나타냅니다.
@AutoConfigureMockMvc(addFilters = false)       // MockMvc를 자동으로 설정합니다.
@Transactional                                  // 각 테스트 메서드가 종료되면 롤백됩니다.
public class ApiV1OrderControllerTest {

    @Autowired MockMvc mvc;

    @Autowired
    MemberRepository memberRepository;
    @Autowired
    ItemRepository itemRepository;
    @Autowired
    OrderRepository orderRepository;

    private Long actorId;
    private Long itemAId;
    private Long itemBId;

    @BeforeEach
    void setUp() {
        // =========================
        //    테스트용 회원/상품 시드
        // =========================

        Member member = Member.createUser("user1@test.com","11111", "서울", "12345");
        actorId = memberRepository.save(member).getId();

        Item itemA = Item.createItem("아메리카노", 3000, 99);
        Item itemB = Item.createItem("카페라떼", 4000, 99);

        itemAId = itemRepository.save(itemA).getId();
        itemBId = itemRepository.save(itemB).getId();
    }

    @Test
    @DisplayName("success [POST] /api/v1/orders -- [주문 생성] response: OrderSummaryDto")
    public void order_creates_in_db() throws Exception {
        //given
        String body = """
                {
                    "orderItems": [
                        { "itemId": %d, "count": 2 },
                        { "itemId": %d, "count": 2 }
                    ]
                }
                """.formatted(itemAId, itemBId);
        //when
        ResultActions resultActions = mvc.perform(
                post("/api/v1/orders")
                        .contentType(APPLICATION_JSON)
                        .content(body)
                        .requestAttr("userId", actorId)
        ).andDo(print());

        //then
        Order latestOrder = orderRepository.findTopByMemberIdOrderByIdDesc(actorId).get();

        resultActions
                // ✅ 이 URL이 진짜 이 컨트롤러의 order 메서드로 매핑됐는지까지 확인
                .andExpect(handler().handlerType(ApiV1OrderController.class))
                .andExpect(handler().methodName("order"))

                .andExpect(status().isCreated())

                // ✅ ResultData 필드명: 너 상품 테스트 스타일에 맞춰 resultCode로 검증
                .andExpect(jsonPath("$.resultCode").value("201-1"))
                .andExpect(jsonPath("$.msg").value("%d번 주문이 생성되었습니다".formatted(latestOrder.getId())))

                // ✅ OrderSummaryDto 필드명은 record 기준: orderId/status/orderDate
                .andExpect(jsonPath("$.data.orderId").value(latestOrder.getId()))
                .andExpect(jsonPath("$.data.status").value(latestOrder.getStatus().name()))
                // ✅ 날짜는 DB/직렬화 포맷 차이 때문에 앞부분만 비교하는 게 안전
                .andExpect(jsonPath("$.data.orderDate")
                        .value(Matchers.startsWith(latestOrder.getCreateDate().toString().substring(0, 20))));
    }

    @Test
    @DisplayName("success [GET] /api/v1/orders/my -- [주문 다건 조회] response: List<OrderSummaryDto>")
    public void getMyOrders() throws Exception {
        //given
        mvc.perform(
                post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "orderItems": [ { "itemId": %d, "count": 1 } ] }
                                """.formatted(itemAId))
                        .requestAttr("userId", actorId)
        ).andExpect(status().isCreated());
        Order latestOrder = orderRepository.findTopByMemberIdOrderByIdDesc(actorId).get();

        //when
        ResultActions resultActions = mvc.perform(
                        get("/api/v1/orders/my")
                                .requestAttr("userId", actorId)
                )
                .andDo(print());

        //then
        resultActions
                .andExpect(handler().handlerType(ApiV1OrderController.class))
                .andExpect(handler().methodName("getMyOrders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value("200-1"))
                .andExpect(jsonPath("$.msg").value("%d번 회원의 주문 내역".formatted(actorId)))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].orderId").value(latestOrder.getId()))
                .andExpect(jsonPath("$.data[0].status").value(latestOrder.getStatus().name()))
                .andExpect(jsonPath("$.data[0].orderDate")
                        .value(Matchers.startsWith(latestOrder.getCreateDate().toString().substring(0, 20))));
    }

    @Test
    @DisplayName("success [GET] /api/v1/orders/my/{orderId} -- [주문 단건 조회] response: OrderDetailDto")
    public void getMyOrderDetail() throws Exception {
        //given
        mvc.perform(
                post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "orderItems": [ { "itemId": %d, "count": 2 } ] }
                                """.formatted(itemAId))
                        .requestAttr("userId", actorId)
        ).andExpect(status().isCreated());

        Order latestOrder = orderRepository.findTopByMemberIdOrderByIdDesc(actorId).get();

        //when
        ResultActions resultActions = mvc.perform(
                get("/api/v1/orders/my/{orderId}", latestOrder.getId())
                        .requestAttr("userId", actorId)
        ).andDo(print());

        //then
        resultActions
                .andExpect(handler().handlerType(ApiV1OrderController.class))
                .andExpect(handler().methodName("getMyOrderDetail"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value("200-1"))
                .andExpect(jsonPath("$.msg").value("%d번 회원의 주문 상세".formatted(actorId)))

                .andExpect(jsonPath("$.data.orderId").value(latestOrder.getId()))
                .andExpect(jsonPath("$.data.status").value(latestOrder.getStatus().name()))
                .andExpect(jsonPath("$.data.orderDate").value(Matchers.startsWith(latestOrder.getCreateDate().toString().substring(0, 20))))
                .andExpect(jsonPath("$.data.totalPrice").value(latestOrder.getTotalPrice()))
                .andExpect(jsonPath("$.data.items").isArray())
                .andExpect(jsonPath("$.data.items.length()").value(1))
                .andExpect(jsonPath("$.data.items[0].itemId").value(itemAId))
                .andExpect(jsonPath("$.data.items[0].itemName").value("아메리카노"))
                .andExpect(jsonPath("$.data.items[0].orderPrice").value(3000))
                .andExpect(jsonPath("$.data.items[0].count").value(2));
    }

    @Test
    @DisplayName("success [DELETE] /api/v1/orders/my/{orderId}/cancel -- [주문 단건 조회] response: deletedId")
    public void cancelOrder() throws Exception {
        //given
        mvc.perform(
                post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "orderItems": [ { "itemId": %d, "count": 2 } ] }
                                """.formatted(itemAId))
                        .requestAttr("userId", actorId)
        ).andExpect(status().isCreated());

        Order latestOrder = orderRepository.findTopByMemberIdOrderByIdDesc(actorId).get();

        //when
        ResultActions resultActions = mvc.perform(
                delete("/api/v1/orders/my/{orderId}/cancel", latestOrder.getId())
                        .requestAttr("userId", actorId)
        ).andDo(print());

        //then
        resultActions
                .andExpect(handler().handlerType(ApiV1OrderController.class))
                .andExpect(handler().methodName("cancelMyOrder"))
                .andExpect(jsonPath("$.resultCode").value("200-1"))
                .andExpect(jsonPath("$.msg").value("%d번 주문이 취소되었습니다".formatted(latestOrder.getId())))
                .andExpect(jsonPath("$.data").value(latestOrder.getId()));

    }
    
    @Test
    @DisplayName("fail [GET] /api/v1/orders/my -- [주문 다건 조회] response: List<OrderSummaryDto>")
    public void getMyOrders_unAuthorized() throws Exception {
        //given

        //when
        ResultActions resultActions = mvc.perform(get("/api/v1/orders/my"))
                .andDo(print());
        //then
        resultActions
                .andExpect(handler().handlerType(ApiV1OrderController.class))
                .andExpect(handler().methodName("getMyOrders"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.resultCode").value("401-1"))
                .andExpect(jsonPath("$.msg").value("로그인이 필요합니다."));
    }

    @Test
    @DisplayName("success [GET] /api/v1/orders/{orderId}/payInfo -- [주문결제용 정보] response: OrderPaymentResponse")
    public void getMyPayInfo() throws Exception {
        //given
        mvc.perform(
                post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "orderItems": [ { "itemId": %d, "count": 2 } ] }
                                """.formatted(itemAId))
                        .requestAttr("userId", actorId)
        ).andExpect(status().isCreated());

        Order latestOrder = orderRepository.findTopByMemberIdOrderByIdDesc(actorId).get();
        //when
        ResultActions resultActions = mvc.perform(
                get("/api/v1/orders/{orderId}/payInfo", latestOrder.getId())
                        .requestAttr("userId", actorId)
        ).andDo(print());
        //then
        resultActions
                .andExpect(handler().handlerType(ApiV1OrderController.class))
                .andExpect(handler().methodName("getPaymentInfo"))
                .andExpect(jsonPath("$.resultCode").value("200-1"))
                .andExpect(jsonPath("$.msg").value("%d번 회원의 결제 정보".formatted(actorId)))
                .andExpect(jsonPath("$.data.tossOrderId").value(latestOrder.getTossOrderId()))
                .andExpect(jsonPath("$.data.amount").value(latestOrder.getTotalAmount()))
                .andExpect(jsonPath("$.data.status").value(latestOrder.getStatus().name()));

    }
    @Test
    @DisplayName("fail [POST] /api/v1/orders -- [주문결제용 정보] response: NotEnoughStockException")
    public void order_create_out_of_stock_fail() throws Exception {
        //given
        String body = """
                {
                    "orderItems": [
                        { "itemId": %d, "count": 2 },
                        { "itemId": %d, "count": 100 }
                    ]
                }
                """.formatted(itemAId, itemBId);
        //when
        ResultActions resultActions = mvc.perform(
                post("/api/v1/orders")
                        .contentType(APPLICATION_JSON)
                        .content(body)
                        .requestAttr("userId", actorId)
        ).andDo(print());

        //then
        resultActions
                .andExpect(status().isBadRequest());
    }
}
