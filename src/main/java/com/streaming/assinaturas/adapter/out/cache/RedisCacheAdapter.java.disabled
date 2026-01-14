package com.streaming.assinaturas.adapter.out.cache;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.streaming.assinaturas.domain.port.out.CachePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
@org.springframework.context.annotation.Profile("!dev")
public class RedisCacheAdapter implements CachePort {

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void put(String key, Object value) {
        put(key, value, Duration.ofHours(1));
    }

    @Override
    public void put(String key, Object value, Duration ttl) {
        try {
            String json = objectMapper.writeValueAsString(value);
            redisTemplate.opsForValue().set(key, json, ttl);
            log.debug("Cached: {} (TTL: {})", key, ttl);
        } catch (Exception e) {
            log.error("Error caching key: {}", key, e);
        }
    }

    @Override
    public <T> Optional<T> get(String key, Class<T> type) {
        try {
            String json = redisTemplate.opsForValue().get(key);
            if (json != null) {
                T value = objectMapper.readValue(json, type);
                log.debug("Cache hit: {}", key);
                return Optional.of(value);
            }
            log.debug("Cache miss: {}", key);
            return Optional.empty();
        } catch (Exception e) {
            log.error("Error reading cache key: {}", key, e);
            return Optional.empty();
        }
    }

    @Override
    public void evict(String key) {
        redisTemplate.delete(key);
        log.debug("Evicted: {}", key);
    }

    @Override
    public void evictByPrefix(String prefix) {
        Set<String> keys = redisTemplate.keys(prefix + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
            log.debug("Evicted {} keys with prefix: {}", keys.size(), prefix);
        }
    }

    @Override
    public boolean exists(String key) {
        Boolean exists = redisTemplate.hasKey(key);
        return exists != null && exists;
    }

    @Override
    public void clear() {
        Set<String> keys = redisTemplate.keys("*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
            log.info("Cleared {} keys from cache", keys.size());
        }
    }
}
