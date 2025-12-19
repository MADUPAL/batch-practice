package com.batchp.domain.item.item.service;

import com.batchp.domain.item.item.dto.ItemDto;
import com.batchp.domain.item.item.entity.Item;
import com.batchp.domain.item.item.repository.ItemRepository;
import com.batchp.global.globalException.DuplicateResourceException;
import com.batchp.global.globalException.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * dto로 모두 감싸서 반환
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemService {
    private final ItemRepository itemRepository;

    public List<ItemDto> findAll() {
        return itemRepository.findAll().stream().map(ItemDto::new).toList();
    }

    public ItemDto findById(long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("%d번 상품이 없습니다.".formatted(id)));
        return new ItemDto(item);
    }

    @Transactional
    public ItemDto create(String itemName, int price) {
        if (itemRepository.existsByItemNameIgnoreCase(itemName)) {
            throw new DuplicateResourceException("이미 존재하는 상품명입니다.");
        }
        Item item = new Item(itemName, price);
        Item saved = itemRepository.save(item);

        return new ItemDto(saved);
    }

    @Transactional
    public ItemDto modify(long id, String itemName, int price) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("%d번 상품이 없습니다.".formatted(id)));
        item.modify(itemName, price);

        return new ItemDto(item);
    }

    @Transactional
    public ItemDto delete(long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("%d번 상품이 없습니다.".formatted(id)));
        itemRepository.delete(item);

        return new ItemDto(item);
    }
}
