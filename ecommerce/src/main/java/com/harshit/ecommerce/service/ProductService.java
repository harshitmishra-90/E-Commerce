package com.harshit.ecommerce.service;


import com.harshit.ecommerce.entity.Product;
import com.harshit.ecommerce.repository.ProductRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class ProductService {
    private final ProductRepository productRepo;
    private final RedisTemplate<String,Product> redisTemplate;
    public ProductService(ProductRepository productRepo,RedisTemplate<String, Product> redisTemplate)
    {
        this.productRepo=productRepo;
        this.redisTemplate=redisTemplate;
    }
    //step 1 : check redis
    public Product getPriduct(Long id)
    {
        String key ="product :"+id;
        Product product= redisTemplate.opsForValue().get(key);
        if(product!=null)
        {
            System.out.println("cache hit");
            return product;
        }
        //step 2: cache miss, fetch from mysql
        System.out.println("cache miss");
        product=productRepo.findById(id).orElseThrow(()->
        new RuntimeException("product not found"));

        redisTemplate.opsForValue().set(key,product, Duration.ofMinutes(10));
        return product;
    }


    //cache Invalidation

    public Product updateProduct(Long id,Product updateProduct)
    {
        Product extisting = productRepo.findById(id).orElseThrow(()->new RuntimeException("not found"));
        extisting.setName(updateProduct.getName());
        extisting.setPrice(updateProduct.getPrice());
        extisting.setStock(updateProduct.getStock());

        Product saved=productRepo.save(extisting);

        redisTemplate.delete("product:"+id);
        return saved;
    }

}
