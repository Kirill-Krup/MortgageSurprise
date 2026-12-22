package com.idfinance.credit_scoring_service.service.impl;

import com.idfinance.credit_scoring_service.domain.rule_set.Identifiable;
import com.idfinance.credit_scoring_service.service.CacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RedisCacheService implements CacheService {

    private static final Duration TTL = Duration.ofMinutes(10);

    private final RedisTemplate<String, Object> redisObjectTemplate;

    @Override
    public <T extends Identifiable<?>> void put(String key, T value) {
        if (key == null || value == null) {
            return;
        }
        redisObjectTemplate.opsForValue().set(key, value, TTL);
    }

    @Override
    public <T extends Identifiable<?>> void putAll(String namespace, Set<T> values) {
        if (namespace == null || values == null || values.isEmpty()) {
            return;
        }
        values.forEach(v -> {
            String id = extractId(v);
            if (id != null) {
                put(namespace + ":" + id, v);
            }
        });
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        if (key == null) {
            return null;
        }
        return (T) redisObjectTemplate.opsForValue().get(key);
    }

    @Override
    public void remove(String key) {
        if (key == null) {
            return;
        }
        redisObjectTemplate.delete(key);
    }

    private <T extends Identifiable<?>> String extractId(T value) {
        if (value == null || value.getId() == null) {
            return null;
        }
        return value.getId().toString();
    }
}