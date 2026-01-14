package com.streaming.assinaturas.adapter.out.cache;

import com.streaming.assinaturas.domain.port.out.CachePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

/**
 * Implementação no-op do CachePort para o profile dev.
 * Não armazena dados em cache, apenas loga as operações.
 */
@Slf4j
@Component
@Profile("dev")
public class NoOpCacheAdapter implements CachePort {

    @Override
    public void put(String key, Object value) {
        log.debug("[DEV] Cache put (no-op): {}", key);
    }

    @Override
    public void put(String key, Object value, Duration ttl) {
        log.debug("[DEV] Cache put (no-op): {} with TTL: {}", key, ttl);
    }

    @Override
    public <T> Optional<T> get(String key, Class<T> type) {
        log.debug("[DEV] Cache get (no-op): {}", key);
        return Optional.empty();
    }

    @Override
    public void evict(String key) {
        log.debug("[DEV] Cache evict (no-op): {}", key);
    }

    @Override
    public void evictByPrefix(String prefix) {
        log.debug("[DEV] Cache evict by prefix (no-op): {}", prefix);
    }

    @Override
    public boolean exists(String key) {
        log.debug("[DEV] Cache exists (no-op): {}", key);
        return false;
    }

    @Override
    public void clear() {
        log.debug("[DEV] Cache clear (no-op)");
    }
}