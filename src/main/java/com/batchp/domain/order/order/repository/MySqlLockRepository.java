package com.batchp.domain.order.order.repository;

public interface MySqlLockRepository {
    boolean tryLock(String name, int timeoutSeconds);
    boolean unlock(String name);
}