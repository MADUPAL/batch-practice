package com.batchp.domain.item.item.controller;

import com.batchp.domain.item.item.dto.ItemDto;
import com.batchp.domain.item.item.entity.Item;
import com.batchp.domain.item.item.service.ItemService;
import org.hamcrest.Matchers;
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
    private ItemService itemService;

    @Test
    @DisplayName("상품 등록")
    void t1() throws Exception {
        ResultActions resultActions = mvc
                .perform(
                        post("/api/v1/items")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "itemName" : "커피콩1++",
                                            "price" : 10000,
                                            "quantity": 100
                                        }
                                        """)
                )
                .andDo(print());

        Item item = itemService.findLatest().get();

        resultActions
                .andExpect(handler().handlerType(ApiV1ItemController.class))
                .andExpect(handler().methodName("create"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.resultCode").value("201-1"))
                .andExpect(jsonPath("$.msg").value("%d번 상품이 등록되었습니다.".formatted(item.getId())))
                .andExpect(jsonPath("$.data.id").value(item.getId()))
                .andExpect(jsonPath("$.data.createDate").value(Matchers.startsWith(item.getCreateDate().toString().substring(0, 20))))
                .andExpect(jsonPath("$.data.modifyDate").value(Matchers.startsWith(item.getModifyDate().toString().substring(0, 20))))
                .andExpect(jsonPath("$.data.itemName").value("커피콩1++"))
                .andExpect(jsonPath("$.data.price").value(10000))
                .andExpect(jsonPath("$.data.quantity").value(100));
    }

    @Test
    @DisplayName("상품 수정")
    void t2() throws Exception {
        int id = 1;

        ResultActions resultActions = mvc
                .perform(
                        put("/api/v1/items/" + id)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "itemName" : "커피콩1++",
                                            "price" : 15000,
                                            "quantity": 100
                                        }
                                        """)
                )
                .andDo(print());

        resultActions
                .andExpect(handler().handlerType(ApiV1ItemController.class))
                .andExpect(handler().methodName("modify"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value("200-1"))
                .andExpect(jsonPath("$.msg").value("%d번 상품이 수정되었습니다.".formatted(id)));
    }

    @Test
    @DisplayName("상품 삭제")
    void t3() throws Exception {
        int id = 1;

        ResultActions resultActions = mvc
                .perform(
                        delete("/api/v1/items/" + id)
                )
                .andDo(print());

        resultActions
                .andExpect(handler().handlerType(ApiV1ItemController.class))
                .andExpect(handler().methodName("delete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultCode").value("200-1"))
                .andExpect(jsonPath("$.msg").value("%d번 상품이 삭제되었습니다.".formatted(id)));
    }

    @Test
    @DisplayName("상품 단건조회")
    void t4() throws Exception {
        int id = 1;

        ResultActions resultActions = mvc
                .perform(
                        get("/api/v1/items/" + id)
                )
                .andDo(print());
        ItemDto itemDto = itemService.findById(id);

        resultActions
                .andExpect(handler().handlerType(ApiV1ItemController.class))
                .andExpect(handler().methodName("getItem"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(itemDto.id()))
                .andExpect(jsonPath("$.createDate").value(Matchers.startsWith(itemDto.createDate().toString().substring(0, 20))))
                .andExpect(jsonPath("$.modifyDate").value(Matchers.startsWith(itemDto.modifyDate().toString().substring(0, 20))))
                .andExpect(jsonPath("$.itemName").value(itemDto.itemName()))
                .andExpect(jsonPath("$.price").value(itemDto.price()))
                .andExpect(jsonPath("$.quantity").value(itemDto.quantity()));
    }

    @Test
    @DisplayName("상품 다건조회")
    void t5() throws Exception {

        ResultActions resultActions = mvc
                .perform(
                        get("/api/v1/items")
                )
                .andDo(print());
        List<ItemDto> items = itemService.findAll();

        resultActions
                .andExpect(handler().handlerType(ApiV1ItemController.class))
                .andExpect(handler().methodName("getItems"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(items.size()));

        for (int i = 0; i < items.size(); i++) {
            ItemDto itemDto = items.get(i);
            resultActions
                    .andExpect(jsonPath("$[%d].id".formatted(i)).value(itemDto.id()))
                    .andExpect(jsonPath("$[%d].createDate".formatted(i)).value(Matchers.startsWith(itemDto.createDate().toString().substring(0, 20))))
                    .andExpect(jsonPath("$[%d].modifyDate".formatted(i)).value(Matchers.startsWith(itemDto.modifyDate().toString().substring(0, 20))))
                    .andExpect(jsonPath("$[%d].itemName".formatted(i)).value(itemDto.itemName()))
                    .andExpect(jsonPath("$[%d].price".formatted(i)).value(itemDto.price()))
                    .andExpect(jsonPath("$[%d].quantity".formatted(i)).value(itemDto.quantity()));
        }
    }
}
