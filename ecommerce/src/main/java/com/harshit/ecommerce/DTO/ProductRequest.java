package com.harshit.ecommerce.DTO;


import jakarta.persistence.Column;
import lombok.Data;

@Data
public class ProductRequest {
    private Long id;
    @Column(nullable = false, length =150)
    private String name;
    @Column(nullable = false,precision = 12,scale=2)
    private Double price;
    @Column(nullable = false)
    private Integer stock;
}
