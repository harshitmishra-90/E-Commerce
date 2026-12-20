package com.harshit.ecommerce.config;

import com.harshit.ecommerce.entity.Product;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfg {
    @Bean
    public RedisTemplate<String, Product> productRedisTemplate(RedisConnectionFactory factory)
    {
        RedisTemplate<String,Product> template =new RedisTemplate<>();
        template.setConnectionFactory(factory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(
                new JacksonJsonRedisSerializer<>(Product.class)
        );
        // Hash value serialization
        template.setHashValueSerializer(
                new JacksonJsonRedisSerializer<>(Product.class)
        );
        template.afterPropertiesSet();;
        return template;
    }
}
