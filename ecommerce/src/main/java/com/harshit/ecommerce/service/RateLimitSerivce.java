package com.harshit.ecommerce.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Collections;

@Service
public class RateLimitSerivce {
    private final StringRedisTemplate redisTemplate;

    private static final String SCRIPT = """
            local count = redis.call('INCR',KEYS[1])
            
            if count == 1 then 
                redis.call('EXPIRE',KEYS[1],ARGV[1])
            end
            
            return count
            """;
    private final RedisScript<Long> redisScript =
            new DefaultRedisScript<>(SCRIPT,Long.class);

    public RateLimitSerivce(StringRedisTemplate redisTemplate)
    {
        this.redisTemplate=redisTemplate;
    }
    public boolean isALlowed(String userId)
    {
        long window= Instant.now().getEpochSecond()/60;
        String key ="rate-limit:user:"+userId+":"+window;
        Long count =redisTemplate.execute(
                redisScript, Collections.singletonList(key),
                "120"
        );
        return count !=null && count<=5;
    }
}
