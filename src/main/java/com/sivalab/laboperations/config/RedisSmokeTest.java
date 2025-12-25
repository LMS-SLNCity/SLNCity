package com.sivalab.laboperations.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
public class RedisSmokeTest {

    @Bean
    CommandLineRunner redisTestRunner(StringRedisTemplate redisTemplate) {
        return args -> {
            redisTemplate.opsForValue().set("redis:test", "ok");
            String value = redisTemplate.opsForValue().get("redis:test");
            System.out.println("✅ Redis test value = " + value);
        };
    }
}
