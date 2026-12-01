package com.surprise.mortgagesurprise.service.impl;

import com.surprise.mortgagesurprise.service.RateLimiterRedisService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RedisRateLimiterServiceImpl implements RateLimiterRedisService {

    private static final Logger log = LoggerFactory.getLogger(RedisRateLimiterServiceImpl.class);
    private static final String KEY_PREFIX = "rate-limit:";
    private static final int DEFAULT_LIMIT_PER_MINUTE = 30;
    private static final long TTL_SECONDS = 60L;

    private static final DefaultRedisScript<Long> INCREMENT_WITH_TTL_SCRIPT = new DefaultRedisScript<>(
            "local current = redis.call('INCR', KEYS[1])\n" +
            "if current == 1 then\n" +
            "  redis.call('EXPIRE', KEYS[1], tonumber(ARGV[1]))\n" +
            "end\n" +
            "return current",
            Long.class
    );

    private final StringRedisTemplate redisTemplate;

    @Override
    public boolean allowRequest(UUID userId, String action) {
        String clientKey = userId != null ? "user:" + userId : "anonymous";
        return allowRequest(clientKey, action);
    }

    @Override
    public boolean allowRequest(String clientKey, String action) {
        String key = KEY_PREFIX + action + ":" + clientKey;
        try {
            Long currentCount = redisTemplate.execute(
                    INCREMENT_WITH_TTL_SCRIPT,
                    List.of(key),
                    String.valueOf(TTL_SECONDS)
            );
            var isAllowed = isInLimit(currentCount);
            if (isAllowed) {
                log.info("Allowing request for client: {}, action: {}", clientKey, action);
            } else {
                log.warn("Rate limit exceeded for client: {}, action: {}", clientKey, action);
            }
            return isAllowed;
        } catch (Exception e) {
            log.error("Redis rate limiter error, allowing request by default: {}", e.getMessage());
            return true;
        }
    }

    private boolean isInLimit(Long currentCount) {
        return currentCount != null && currentCount <= DEFAULT_LIMIT_PER_MINUTE;
    }
}
