package com.harshit.ecommerce.controller;


import com.harshit.ecommerce.DTO.ProductRequest;
import com.harshit.ecommerce.entity.Product;
import com.harshit.ecommerce.service.ProductPopularityService;
import com.harshit.ecommerce.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/product")
public class ProductController {
    private final ProductService productService;
    private final ProductPopularityService popularityService;

    public ProductController(ProductService service ,ProductPopularityService popularityService)
    {
        this.productService=service;
        this.popularityService=popularityService;
    }
    @GetMapping("/{id}")
    public Product get(@PathVariable Long id)
    {
        Product p=productService.getProduct(id);
        popularityService.recordView(id);
        return p;
    }
    @PostMapping("/create")
    public Product create(@Valid @RequestBody ProductRequest request)
    {
        return productService.create(request);
    }
}
