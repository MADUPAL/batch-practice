package com.batchp.domain.item.item.repository;

import com.batchp.domain.item.item.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Long> {

    List<Item> findByDeletedFalse();
    Optional<Item> findByIdAndDeletedFalse(Long id);
    /**
     * select
     * case when count(*) > 0 then true else false end
     * from item
     * where item_name = ?
     */
    boolean existsByItemNameIgnoreCaseAndDeletedFalse(String itemName);

    //test
    Optional<Item> findFirstByOrderByIdDesc();
}
