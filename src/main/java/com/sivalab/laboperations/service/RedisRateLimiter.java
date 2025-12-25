package com.sivalab.laboperations.service;

import com.sivalab.laboperations.util.RatelimitResult;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RedisRateLimiter  {
    private final StringRedisTemplate redisTemplate;

    public RedisRateLimiter(StringRedisTemplate redisTemplate){
            this.redisTemplate= redisTemplate;
    }
    public RatelimitResult checkRatelimit(String key, int limit, int windowSeconds){
        long now = System.currentTimeMillis();
        long windowStart = now - windowSeconds*1000L;

        ZSetOperations<String, String> zset = redisTemplate.opsForZSet();

        zset.removeRangeByScore(key, 0, windowStart);

        Long count = zset.size(key);
        long currentCount = count == null ? 0 : count;
        boolean allowed = currentCount<limit;
        if(allowed){
            zset.add(key,String.valueOf(now),now);
            redisTemplate.expire(key, Duration.ofSeconds(windowSeconds));
            currentCount++;
        }
        long remaining = Math.max(0,limit-currentCount);

        long oldest = zset.range(key,0,0)
                .stream().findFirst()
                .map(Long::valueOf)
                .orElse(now);

        long resetEpochSeconds = (oldest+windowSeconds*1000L)/1000;

        return new RatelimitResult(
                allowed,
                limit,
                remaining,
                resetEpochSeconds
        );
    }
}
