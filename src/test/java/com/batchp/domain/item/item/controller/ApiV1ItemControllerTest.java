package com.batchp.domain.item.item.controller;

import com.batchp.domain.item.item.entity.Item;
import com.batchp.domain.item.item.repository.ItemRepository;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@ActiveProfiles("test")     // 테스트 환경에서는 test 프로파일을 활성화합니다.
@SpringBootTest             // 스프링부트 테스트 클래스임을 나타냅니다.
@AutoConfigureMockMvc       // MockMvc를 자동으로 설정합니다.
@Transactional              // 각 테스트 메서드가 종료되면 롤백됩니다.
public class ApiV1ItemControllerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    ItemRepository itemRepository;

    @BeforeEach
    void setUp() {
    }

    @Test
    @DisplayName("상품 다건조회")
    void t1() throws Exception {

        ResultActions resultActions = mvc
                .perform(
                        get("/api/v1/items")
                )
                .andDo(print());
        List<Item> items = itemRepository.findAll();

        resultActions
                .andExpect(handler().handlerType(ApiV1ItemController.class))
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
    @DisplayName("상품 단건조회")
    void t2() throws Exception {
        int itemId = 5;//baseInit에서 5개 만들어둠

        ResultActions resultActions = mvc
                .perform(
                        get("/api/v1/items/{itemId}", itemId)
                )
                .andDo(print());
        Item item = itemRepository.findFirstByOrderByIdDesc().get();

        resultActions
                .andExpect(handler().handlerType(ApiV1ItemController.class))
                .andExpect(handler().methodName("getItem"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(item.getId()))
                .andExpect(jsonPath("$.createDate").value(Matchers.startsWith(item.getCreateDate().toString().substring(0, 20))))
                .andExpect(jsonPath("$.modifyDate").value(Matchers.startsWith(item.getModifyDate().toString().substring(0, 20))))
                .andExpect(jsonPath("$.itemName").value(item.getItemName()))
                .andExpect(jsonPath("$.price").value(item.getPrice()))
                .andExpect(jsonPath("$.quantity").value(item.getStockQuantity()));
    }
}
