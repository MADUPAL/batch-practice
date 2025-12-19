package com.batchp.domain.item.item.repository;

import com.batchp.domain.item.item.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Long> {


    /**
     * select
     * case when count(*) > 0 then true else false end
     * from item
     * where item_name = ?
     */
    boolean existsByItemNameIgnoreCase(String itemName);

}
