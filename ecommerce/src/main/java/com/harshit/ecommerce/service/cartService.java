package com.harshit.ecommerce.service;

import com.harshit.ecommerce.DTO.CartItemRequest;
import com.harshit.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class cartService {

    private final StringRedisTemplate redis;
    private final ProductRepository products;

    // Get all cart items
    public Map<Object, Object> get(String username) {

        return redis.opsForHash().entries(key(username));
    }

    // Add product to cart
    public void add(String username, CartItemRequest request) {

        // Check whether product exists
        if (!products.existsById(request.productId())) {
            throw new IllegalArgumentException("Product not found");
        }

        String cartKey = key(username);

        // Add product and increment its quantity
        redis.opsForHash().increment(
                cartKey,
                request.productId().toString(),
                request.quantity()
        );

        // Set cart expiration to 7 days
        redis.expire(cartKey, Duration.ofDays(7));
    }

    // Remove a particular product from cart
    public void remove(String username, Long productId) {

        redis.opsForHash().delete(
                key(username),
                productId.toString()
        );
    }

    // Clear entire cart
    public void clear(String username) {

        redis.delete(key(username));
    }

    // Generate unique Redis key for each user
    private String key(String username) {

        return "cart:" + username;
    }
}