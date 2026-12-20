package com.harshit.ecommerce.service;


import com.harshit.ecommerce.DTO.ProductRequest;
import com.harshit.ecommerce.entity.Product;
import com.harshit.ecommerce.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class ProductService {
    private final ProductRepository productRepo;
    private final RedisTemplate<String,Product> redisTemplate;
    private final ModelMapper modelMapper;
    public ProductService(ProductRepository productRepo,RedisTemplate<String, Product> redisTemplate,ModelMapper modelMapper)
    {
        this.modelMapper=modelMapper;
        this.productRepo=productRepo;
        this.redisTemplate=redisTemplate;
    }
    //step 1 : check redis
    public Product getProduct(Long id)
    {
        String key ="product :"+id;
        try {
            Product product = redisTemplate.opsForValue().get(key);
            if (product != null) {
                System.out.println("cache hit");
                return product;
            }
            //step 2: cache miss, fetch from mysql
            System.out.println("cache miss");
        }
        catch(RuntimeException e) {
            System.out.println("redis is not working");
        }
            Product product = productRepo.findById(id).orElseThrow(() ->
                    new RuntimeException("product not found"));

            redisTemplate.opsForValue().set(key, product, Duration.ofMinutes(10));
            return product;

    }

    @Transactional
    public Product create(ProductRequest request)
    {
        Product product = modelMapper.map(request,Product.class);
        return productRepo.save(product);
    }

    //cache Invalidation

    @Transactional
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
    @Transactional
    public void delete(Long Id)
    {
        Product extisting = productRepo.findById(Id).orElseThrow(()-> new RuntimeException("not found "));
        productRepo.delete(extisting);
    }

}
