package com.batchp.domain.item.item.controller;

import com.batchp.domain.item.item.dto.ItemDto;
import com.batchp.domain.item.item.service.ItemService;
import com.batchp.global.resultData.ResultData;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/items")
@Validated
@RequiredArgsConstructor
public class ApiV1ItemController {
    private final ItemService itemService;

    @GetMapping
    public List<ItemDto> getItems() {
        return itemService.findAll();
    }

    @GetMapping("/{id}")
    public ItemDto getItem(@PathVariable @Positive long id) {
        return itemService.findById(id);
    }

    record ItemCreateReqBody(
            @NotBlank
            @Size(min = 2, max = 100)
            String itemName,
            @Positive
            int price,
            @Positive
            int quantity
    ) {}
    @PostMapping
    public ResultData<ItemDto> create(
            @Valid @RequestBody ItemCreateReqBody reqBody
    ) {
        ItemDto itemDto = itemService.create(reqBody.itemName(), reqBody.price(), reqBody.quantity);

        return new ResultData<>(
                "201-1",
                "%d번 상품이 등록되었습니다.".formatted(itemDto.id()),
                itemDto
        );
    }

    record ItemModifyReqBody(
            @NotBlank
            @Size(min = 2, max = 100)
            String itemName,
            @Positive
            int price,
            @Positive
            int quantity
    ) {}
    @PutMapping("/{id}")
    public ResultData<ItemDto> modify(
            @PathVariable @Positive long id,
            @Valid @RequestBody ItemModifyReqBody reqBody
    ) {
        ItemDto modified = itemService.modify(id, reqBody.itemName(), reqBody.price(),reqBody.quantity());

        return new ResultData<>(
                "200-1",
                "%d번 상품이 수정되었습니다.".formatted(id),
                modified
        );
    }

    @DeleteMapping("/{id}")
    public ResultData<ItemDto> delete(@PathVariable @Positive long id) {
        ItemDto itemDto = itemService.delete(id);

        return new ResultData<>(
                "200-1",
                "%d번 상품이 삭제되었습니다.".formatted(id),
                itemDto
        );
    }
}
