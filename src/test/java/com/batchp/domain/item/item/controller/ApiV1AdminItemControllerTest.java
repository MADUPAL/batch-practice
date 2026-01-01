package com.batchp.domain.item.item.controller;

import com.batchp.domain.item.item.dto.ItemDto;
import com.batchp.domain.item.item.entity.Item;
import com.batchp.domain.item.item.repository.ItemRepository;
import com.batchp.domain.item.item.service.AdminItemService;
import com.batchp.domain.member.member.entity.Member;
import com.batchp.domain.member.member.repository.MemberRepository;
import com.batchp.domain.member.member.service.MemberService;
import com.batchp.global.auth.JwtProvider;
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

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test")     // 테스트 환경에서는 test 프로파일을 활성화합니다.
@SpringBootTest             // 스프링부트 테스트 클래스임을 나타냅니다.
@AutoConfigureMockMvc       // MockMvc를 자동으로 설정합니다.
@Transactional              // 각 테스트 메서드가 종료되면 롤백됩니다.
public class ApiV1AdminItemControllerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    JwtProvider jwtProvider;
    @Autowired
    MemberRepository memberRepository;
    @Autowired
    private ItemRepository itemRepository;

    private String adminAccessToken;
    private String userAccessToken;

    @BeforeEach
    void setUp() {
        Member admin = memberRepository.findById(1L).get();
        Member user = memberRepository.findById(2L).get();

        adminAccessToken = jwtProvider.createAccessToken(admin);
        userAccessToken = jwtProvider.createAccessToken(user);
    }

    @Test
    @DisplayName("success [POST] /api/v1/admin/items -- [create] response: ItemDto")
    void t1_admin_item_create_success() throws Exception {
        //given
        String body = """
                    {
                        "itemName": "커피콩A",
                        "price": 10000,
                        "quantity": 100
                    }
                    """;

        //when
        ResultActions resultActions = mvc.perform(
                        post("/api/v1/admin/items")
                                .header("Authorization", "Bearer " + adminAccessToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                )
                .andDo(print());

        //then
        Item item = itemRepository.findFirstByOrderByIdDesc().orElseThrow();

        resultActions
                .andExpect(handler().handlerType(ApiV1AdminItemController.class))
                .andExpect(handler().methodName("create"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.resultCode").value("201-1"))
                .andExpect(jsonPath("$.msg").value("%d번 상품이 등록되었습니다.".formatted(item.getId())))
                .andExpect(jsonPath("$.data.id").value(item.getId()))
                .andExpect(jsonPath("$.data.createDate").value(Matchers.startsWith(item.getCreateDate().toString().substring(0, 20))))
                .andExpect(jsonPath("$.data.modifyDate").value(Matchers.startsWith(item.getModifyDate().toString().substring(0, 20))))
                .andExpect(jsonPath("$.data.itemName").value("커피콩A"))
                .andExpect(jsonPath("$.data.price").value(10000))
                .andExpect(jsonPath("$.data.quantity").value(100));
    }

    @Test
    @DisplayName("success [POST] /api/v1/admin/items/{itemId} -- [modify] response: ItemDto")
    public void t2_admin_item_modify_success() throws Exception {
        //given
        Item saved = itemRepository.save(Item.createItem("기본상품", 5000, 10));
        //when
        ResultActions resultActions = mvc.perform(
                put("/api/v1/admin/items/{itemId}", saved.getId())
                        .header("Authorization", "Bearer " + adminAccessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "itemName": "커피콩A+",
                                    "price": 20000,
                                    "quantity": 100
                                }
                                """)
        ).andDo(print());
        //then
        Item modified = itemRepository.findById(saved.getId()).orElseThrow();

        resultActions
                .andExpect(handler().handlerType(ApiV1AdminItemController.class))
                .andExpect(handler().methodName("modify"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value("200-1"))
                .andExpect(jsonPath("$.msg").value("%d번 상품이 수정되었습니다.".formatted(modified.getId())))
                .andExpect(jsonPath("$.data.id").value(modified.getId()))
                .andExpect(jsonPath("$.data.createDate").value(Matchers.startsWith(modified.getCreateDate().toString().substring(0, 20))))
                .andExpect(jsonPath("$.data.modifyDate").value(Matchers.startsWith(modified.getModifyDate().toString().substring(0, 20))))
                .andExpect(jsonPath("$.data.itemName").value("커피콩A+"))
                .andExpect(jsonPath("$.data.price").value(20000))
                .andExpect(jsonPath("$.data.quantity").value(100));

        assertThat(modified.getItemName()).isEqualTo("커피콩A+");
        assertThat(modified.getPrice()).isEqualTo(20000);
        assertThat(modified.getStockQuantity()).isEqualTo(100);
    }

    @Test
    @DisplayName("success [DELETE] /api/v1/admin/items/{itemId} -- [delete] response: ItemDto")
    public void t3_admin_item_soft_delete_success() throws Exception {
        //given
        Item saved = itemRepository.save(Item.createItem("기본상품", 5000, 10));
        //when
        ResultActions resultActions = mvc.perform(
                delete("/api/v1/admin/items/{itemId}", saved.getId())
                        .header("Authorization", "Bearer " + adminAccessToken)
        ).andDo(print());
        //then
        resultActions
                .andExpect(jsonPath("$.resultCode").value("200-1"))
                .andExpect(jsonPath("$.msg").value("%d번 상품이 삭제되었습니다.".formatted(saved.getId())))
                .andExpect(jsonPath("$.data.id").value(saved.getId()))
                .andExpect(jsonPath("$.data.createDate").value(Matchers.startsWith(saved.getCreateDate().toString().substring(0, 20))))
                .andExpect(jsonPath("$.data.modifyDate").value(Matchers.startsWith(saved.getModifyDate().toString().substring(0, 20))))
                .andExpect(jsonPath("$.data.itemName").value("기본상품_DELETED_%d".formatted(saved.getId())))
                .andExpect(jsonPath("$.data.price").value(5000))
                .andExpect(jsonPath("$.data.quantity").value(10));

        assertThat(saved.isDeleted()).isEqualTo(true);
    }

    @Test
    @DisplayName("success [GET] /api/v1/admin/items -- [getItems] response: ItemDto")
    public void t4_admin_get_all_items_success() throws Exception {
        //given
        //when
        ResultActions resultActions = mvc.perform(
                get("/api/v1/admin/items")
                        .header("Authorization", "Bearer " + adminAccessToken)
        ).andDo(print());

        //then
        List<Item> items = itemRepository.findAll();

        resultActions
                .andExpect(handler().handlerType(ApiV1AdminItemController.class))
                .andExpect(handler().methodName("getItems"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(items.size()));

        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            resultActions
                    .andExpect(jsonPath("$[%d].id".formatted(i)).value(item.getId()))
                    .andExpect(jsonPath("$[%d].createDate".formatted(i)).value(Matchers.startsWith(item.getCreateDate().toString().substring(0, 20))))
                    .andExpect(jsonPath("$[%d].modifyDate".formatted(i)).value(Matchers.startsWith(item.getModifyDate().toString().substring(0, 20))))
                    .andExpect(jsonPath("$[%d].itemName".formatted(i)).value(item.getItemName()))
                    .andExpect(jsonPath("$[%d].price".formatted(i)).value(item.getPrice()))
                    .andExpect(jsonPath("$[%d].quantity".formatted(i)).value(item.getStockQuantity()));
        }
    }

    @Test
    @DisplayName("success [GET] /api/v1/admin/items/{itemId} -- [getItems] response: ItemDto")
    public void t5_admin_get_item_success() throws Exception {
        //given
        long itemId = 1L;
        //when
        ResultActions resultActions = mvc.perform(
                get("/api/v1/admin/items/{itemId}", itemId)
                        .header("Authorization", "Bearer " + adminAccessToken)
        ).andDo(print());
        //then
        Item item = itemRepository.findById(itemId).get();
        resultActions
                .andExpect(jsonPath("$.id").value(item.getId()))
                .andExpect(jsonPath("$.createDate").value(Matchers.startsWith(item.getCreateDate().toString().substring(0, 20))))
                .andExpect(jsonPath("$.modifyDate").value(Matchers.startsWith(item.getModifyDate().toString().substring(0, 20))))
                .andExpect(jsonPath("$.itemName").value(item.getItemName()))
                .andExpect(jsonPath("$.price").value(item.getPrice()))
                .andExpect(jsonPath("$.quantity").value(item.getStockQuantity()));

        assertThat(item.getId()).isEqualTo(itemId);
    }

    @Test
    @DisplayName("fail [POST] /api/v1/admin/items -- [create] response: exception401")
    void t6_admin_item_create_unauthorized_noToken_fail() throws Exception {
        //given
        String body = """
                    {
                        "itemName": "커피콩A",
                        "price": 10000,
                        "quantity": 100
                    }
                    """;

        //when
        ResultActions resultActions = mvc.perform(
                        post("/api/v1/admin/items")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                )
                .andDo(print());

        //then
        resultActions
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("fail [POST] /api/v1/admin/items -- [create] response: exception403")
    void t7_admin_item_create_forbidden_userToken_fail() throws Exception {
        //given
        String body = """
                    {
                        "itemName": "커피콩A",
                        "price": 10000,
                        "quantity": 100
                    }
                    """;
        //when
        ResultActions resultActions = mvc.perform(
                        post("/api/v1/admin/items")
                                .header("Authorization", "Bearer " + userAccessToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                )
                .andDo(print());

        //then
        resultActions
                .andExpect(status().isForbidden());
    }
}
