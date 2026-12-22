package com.harshit.ecommerce.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length =150)
    private String name;
    @Column(nullable = false,precision = 12,scale=2)
    private BigDecimal price;
    @Column(nullable = false)
    private Integer stock;
}
