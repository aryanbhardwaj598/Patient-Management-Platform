package com.pm.gateway.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class RateLimitingService {

    private final ReactiveRedisTemplate<String, String> redisTemplate;

    private static final String RATE_LIMIT_PREFIX = "rate_limit:";
    private static final int DEFAULT_REQUESTS_PER_MINUTE = 100;
    private static final int DEFAULT_BURST_CAPACITY = 200;

    public Mono<Boolean> isAllowed(String clientIp, String endpoint) {
        String key = RATE_LIMIT_PREFIX + clientIp + ":" + endpoint;
        String windowKey = key + ":" + getCurrentMinute();

        return redisTemplate.opsForValue().increment(windowKey)
                .flatMap(currentCount -> {
                    if (currentCount == 1) {
                        // First request in this minute, set expiration
                        return redisTemplate.expire(windowKey, Duration.ofMinutes(2))
                                .then(Mono.just(currentCount <= DEFAULT_REQUESTS_PER_MINUTE));
                    } else {
                        return Mono.just(currentCount <= DEFAULT_REQUESTS_PER_MINUTE);
                    }
                })
                .onErrorReturn(true); // Allow on error to avoid blocking legitimate requests
    }

    public Mono<Boolean> isAllowedWithCustomLimit(String clientIp, String endpoint, int requestsPerMinute) {
        String key = RATE_LIMIT_PREFIX + clientIp + ":" + endpoint;
        String windowKey = key + ":" + getCurrentMinute();

        return redisTemplate.opsForValue().increment(windowKey)
                .flatMap(currentCount -> {
                    if (currentCount == 1) {
                        return redisTemplate.expire(windowKey, Duration.ofMinutes(2))
                                .then(Mono.just(currentCount <= requestsPerMinute));
                    } else {
                        return Mono.just(currentCount <= requestsPerMinute);
                    }
                })
                .onErrorReturn(true);
    }

    public Mono<Void> resetRateLimit(String clientIp, String endpoint) {
        String key = RATE_LIMIT_PREFIX + clientIp + ":" + endpoint;
        return redisTemplate.delete(key).then();
    }

    public Mono<Long> getCurrentRequestCount(String clientIp, String endpoint) {
        String key = RATE_LIMIT_PREFIX + clientIp + ":" + endpoint;
        String windowKey = key + ":" + getCurrentMinute();

        return redisTemplate.opsForValue().get(windowKey)
                .map(Long::parseLong)
                .defaultIfEmpty(0L);
    }

    private String getCurrentMinute() {
        return String.valueOf(Instant.now().getEpochSecond() / 60);
    }
}
