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
import java.util.Optional;

/**
 * dto로 모두 감싸서 반환
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemService {
    private final ItemRepository itemRepository;

    public List<ItemDto> findAll() {
        return itemRepository.findByDeletedFalse()
                .stream()
                .map(ItemDto::from)
                .toList();
    }

    public ItemDto findById(long id) {
        Item item = itemRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(()-> new ResourceNotFoundException("%d번 상품이 없습니다.".formatted(id)));
        return ItemDto.from(item);
    }

    @Transactional
    public ItemDto create(String itemName, int price, int quantity) {
        if (itemRepository.existsByItemNameIgnoreCaseAndDeletedFalse(itemName)) {
            throw new DuplicateResourceException("이미 존재하는 상품명입니다.");
        }
        Item item = Item.createItem(itemName, price, quantity);
        Item saved = itemRepository.save(item);

        return ItemDto.from(saved);
    }

    @Transactional
    public ItemDto modify(long id, String itemName, int price, int quantity) {
        Item item = itemRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("%d번 상품이 없습니다.".formatted(id)));
        item.modify(itemName, price, quantity);

        return ItemDto.from(item);
    }

    @Transactional
    public ItemDto delete(long id) {
        Item item = itemRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("%d번 상품이 없습니다.".formatted(id)));
        item.delete();

        return ItemDto.from(item);
    }

    public Optional<Item> findLatest() {
        return itemRepository.findFirstByOrderByIdDesc();
    }

    public long count() {
        return itemRepository.count();
    }
}
