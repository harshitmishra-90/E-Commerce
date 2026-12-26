package com.harshit.ecommerce.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import java.util.Set;

public class ProductPopularityService {
    private final StringRedisTemplate redisTemplate;

    public ProductPopularityService(StringRedisTemplate redis)
    {
        this.redisTemplate=redis;
    }
    public void recordView(Long ProductId)
    {
        redisTemplate.opsForZSet().incrementScore("product:views",ProductId.toString(),1);
    }
    public Set<ZSetOperations.TypedTuple<String>> top(int limit)
    {
        int safe=Math.max(1,Math.min(limit,100));
        return redisTemplate.opsForZSet().reverseRangeWithScores("product:views",0,safe-1L);
    }
}
