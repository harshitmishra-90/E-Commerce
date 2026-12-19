package com.harshit.ecommerce.service;


import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class cartService {
    private final StringRedisTemplate redisTemplate;
    cartService(StringRedisTemplate redisTemplate)
    {
        this.redisTemplate=redisTemplate;
    }
    public void addtToCart(Long userId, Long productId,Integer quantity) {
        String key = "cart" + userId;
        redisTemplate.opsForHash().increment(
                key, productId.toString(), quantity
        );
    }
    public Map<Object,Object> getCart(Long userId)
    {
        String key="cart:" +userId;
        return redisTemplate.opsForHash().entries(key);
    }

    public void remoceFromCart(Long userId,Long productId)
    {
        String key="cart:"+userId;
        redisTemplate.opsForHash().delete(key,productId.toString());
    }
}
