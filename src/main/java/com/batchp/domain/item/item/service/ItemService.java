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

    public long count() {
        return itemRepository.count();
    }

    public Optional<Item> findLatest() {
        return itemRepository.findFirstByOrderByIdDesc();
    }

}
