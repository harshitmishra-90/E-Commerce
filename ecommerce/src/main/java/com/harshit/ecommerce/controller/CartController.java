package com.harshit.ecommerce.controller;

import com.harshit.ecommerce.DTO.CartItemRequest;
import com.harshit.ecommerce.service.cartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final cartService service;

    // Get cart
    @GetMapping
    public Map<Object, Object> get(Authentication auth) {

        return service.get(auth.getName());
    }

    // Add product to cart
    @PostMapping("/items")
    public Map<Object, Object> add(
            Authentication auth,
            @Valid @RequestBody CartItemRequest request) {

        service.add(auth.getName(), request);

        return service.get(auth.getName());
    }

    // Remove product from cart
    @DeleteMapping("/items/{productId}")
    public Map<Object, Object> remove(
            Authentication auth,
            @PathVariable Long productId) {

        service.remove(auth.getName(), productId);

        return service.get(auth.getName());
    }

    // Clear entire cart
    @DeleteMapping
    public void clear(Authentication auth) {

        service.clear(auth.getName());
    }
}