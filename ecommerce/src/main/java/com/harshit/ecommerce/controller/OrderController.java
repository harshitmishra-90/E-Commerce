package com.harshit.ecommerce.controller;

import com.harshit.ecommerce.DTO.OrderRequest;
import com.harshit.ecommerce.entity.CustomerOrder;
import com.harshit.ecommerce.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

public class OrderController {

    private final OrderService service;
    public OrderController(OrderService service) { this.service=service; }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerOrder place(Authentication auth, @Valid @RequestBody OrderRequest request) { return service.place(auth.getName(), request); }
}


