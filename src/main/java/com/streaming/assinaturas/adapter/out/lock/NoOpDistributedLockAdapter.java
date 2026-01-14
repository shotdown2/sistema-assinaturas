package com.streaming.assinaturas.adapter.out.lock;

import com.streaming.assinaturas.domain.port.out.DistributedLockPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.function.Supplier;

/**
 * Implementação no-op do DistributedLockPort para o profile dev.
 * Sempre retorna sucesso e executa as ações sem lock distribuído real.
 */
@Slf4j
@Component
@Profile("dev")
public class NoOpDistributedLockAdapter implements DistributedLockPort {

    @Override
    public boolean executeWithLock(String lockKey, Duration waitTime, Duration leaseTime, Runnable action) {
        log.debug("[DEV] Executing with lock (no-op): {}", lockKey);
        action.run();
        return true;
    }

    @Override
    public <T> T executeWithLock(String lockKey, Duration waitTime, Duration leaseTime, Supplier<T> action) {
        log.debug("[DEV] Executing with lock (no-op): {}", lockKey);
        return action.get();
    }

    @Override
    public boolean tryLock(String lockKey, Duration waitTime, Duration leaseTime) {
        log.debug("[DEV] Try lock (no-op): {}", lockKey);
        return true;
    }

    @Override
    public void unlock(String lockKey) {
        log.debug("[DEV] Unlock (no-op): {}", lockKey);
    }
}
