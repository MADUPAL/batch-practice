package com.batchp.domain.order.order.repository;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@Slf4j
public class MySqlLockRepositoryImpl implements MySqlLockRepository {
    private final EntityManager em;

    @Override
    public boolean tryLock(String name, int timeoutSeconds) {
        Object result = em.createNativeQuery("SELECT GET_LOCK(:name, :timeout)")
                .setParameter("name", name)
                .setParameter("timeout", timeoutSeconds)
                .getSingleResult();

        boolean ok = result != null && ((Number) result).intValue() == 1;
        if (!ok) {
            // 0: 현재 커넥션이 소유한 락이 아님, NULL: 그런 락이 없음
            log.debug("Failed to GET_LOCK. name={}, result={}", name, result);
        }
        return ok;
    }

    @Override
    public boolean unlock(String name) {
        Object result = em.createNativeQuery("SELECT RELEASE_LOCK(:name)")
                .setParameter("name", name)
                .getSingleResult();
        boolean ok = result != null && ((Number) result).intValue() == 1;
        if (!ok) {
            // 0: 현재 커넥션이 소유한 락이 아님, NULL: 그런 락이 없음
            log.warn("Failed to RELEASE_LOCK. name={}, result={}", name, result);
        }
        return ok;
    }
}
