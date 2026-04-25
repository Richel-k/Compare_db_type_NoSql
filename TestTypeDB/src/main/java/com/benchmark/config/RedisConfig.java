package com.benchmark.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
public class RedisConfig {

    // Crée explicitement la factory de connexion Redis
    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        // Lit automatiquement spring.data.redis.host et port depuis
        // application.properties
        return new LettuceConnectionFactory();
    }

    // Crée explicitement le template que RedisBenchmarkService va injecter
    @Bean
    public StringRedisTemplate stringRedisTemplate(
            RedisConnectionFactory redisConnectionFactory) {
        return new StringRedisTemplate(redisConnectionFactory);
    }
}