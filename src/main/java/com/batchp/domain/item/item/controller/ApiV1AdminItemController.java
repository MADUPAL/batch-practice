package com.batchp.domain.item.item.controller;

import com.batchp.domain.item.item.dto.ItemDto;
import com.batchp.domain.item.item.service.AdminItemService;
import com.batchp.domain.member.member.entity.Role;
import com.batchp.domain.order.order.exception.ForbiddenException;
import com.batchp.global.resultData.ResultData;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/items")
@RequiredArgsConstructor
public class ApiV1AdminItemController {
    private final AdminItemService adminItemService;

    @GetMapping("/{itemId}")
    public ItemDto getItem(
            @PathVariable long itemId
    ) {
        return adminItemService.findById(itemId);
    }

    @GetMapping
    public List<ItemDto> getItems() {
        return adminItemService.findAll();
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

        ItemDto itemDto = adminItemService.create(reqBody.itemName(), reqBody.price(), reqBody.quantity);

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
    @PutMapping("/{itemId}")
    public ResultData<ItemDto> modify(
            @PathVariable @Positive long itemId,
            @Valid @RequestBody ItemModifyReqBody reqBody
    ) {
        ItemDto modified = adminItemService.modify(itemId, reqBody.itemName(), reqBody.price(),reqBody.quantity());

        return new ResultData<>(
                "200-1",
                "%d번 상품이 수정되었습니다.".formatted(itemId),
                modified
        );
    }

    @DeleteMapping("/{itemId}")
    public ResultData<ItemDto> delete(@PathVariable @Positive long itemId) {
        ItemDto itemDto = adminItemService.delete(itemId);

        return new ResultData<>(
                "200-1",
                "%d번 상품이 삭제되었습니다.".formatted(itemId),
                itemDto
        );
    }

}
