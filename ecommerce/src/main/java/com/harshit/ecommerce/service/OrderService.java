package com.harshit.ecommerce.service;

import com.harshit.ecommerce.DTO.OrderRequest;
import com.harshit.ecommerce.entity.CustomerOrder;
import com.harshit.ecommerce.entity.Product;
import com.harshit.ecommerce.repository.OrderRepository;
import com.harshit.ecommerce.repository.ProductRepository;

import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class OrderService {

    private final ProductRepository productRepo;
    private final OrderRepository orderRepo;
    private final StringRedisTemplate redisTemplate;

    public OrderService(
            ProductRepository productRepo,
            OrderRepository orderRepo,
            StringRedisTemplate redisTemplate) {

        this.productRepo = productRepo;
        this.orderRepo = orderRepo;
        this.redisTemplate = redisTemplate;
    }

    @Transactional
    public CustomerOrder place(String username, OrderRequest request) {

        Product product = productRepo.findById(request.getProductId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found"));

        int changed = productRepo.reserveStock(
                product.getId(),
                request.getQuantity()
        );

        if (changed == 0) {
            throw new IllegalArgumentException("Insufficient stock");
        }

        BigDecimal totalAmount = product.getPrice()
                .multiply(BigDecimal.valueOf(request.getQuantity()));

        CustomerOrder order = orderRepo.save(
                new CustomerOrder(
                        username,
                        product.getId(),
                        request.getQuantity(),
                        totalAmount
                )
        );

        // Publish event after successful database commit
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {

                        RecordId eventId = redisTemplate.opsForStream().add(
                                "order-events",
                                Map.of(
                                        "orderId", order.getId().toString(),
                                        "username", username,
                                        "productId", product.getId().toString(),
                                        "quantity", request.getQuantity().toString(),
                                        "amount", order.getTotalAmount().toPlainString(),
                                        "eventType", "ORDER_CREATED"
                                )
                        );

                        if (eventId == null) {
                            throw new IllegalStateException(
                                    "Could not publish order event"
                            );
                        }
                    }
                }
        );

        return order;
    }
}




//Customer places order
//        |
//v
//Create CustomerOrder
//        |
//v
//Save order in MySQL
//        |
//v
//Database transaction commits
//        |
//v
//afterCommit() executes
//        |
//v
//Publish event to Redis Stream
//        |
//v
//Other services consume the event