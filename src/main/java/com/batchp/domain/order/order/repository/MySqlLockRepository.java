package com.batchp.domain.order.order.repository;

import com.batchp.domain.order.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MySqlLockRepository extends JpaRepository<Order, Long> {

    @Query(value = "SELECT GET_LOCK(:name, :timeoutSeconds)", nativeQuery = true)
    Integer getLock(@Param("name") String name, @Param("timeoutSeconds") int timeoutSeconds);

    @Query(value = "SELECT RELEASE_LOCK(:name)", nativeQuery = true)
    Integer releaseLock(@Param("name") String name);
}