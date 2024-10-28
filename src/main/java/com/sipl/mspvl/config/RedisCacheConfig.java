package com.sipl.mspvl.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class RedisCacheConfig {

    @Value("${spring.redis.host}")
    private String redisHost;

    @Value("${spring.redis.port}")
    private int redisPort;

    @Value("${spring.redis.password}")
    private String redisPassword;

    @Value("${spring.redis.auth.enabled}")
    private boolean redisAuthEnabled;

    @Bean
    public JedisConnectionFactory jedisConnectionFactory() {
        log.info("Creating JedisConnectionFactory instance for redis cache");
        RedisStandaloneConfiguration redisConfiguration = new RedisStandaloneConfiguration(redisHost, redisPort);
        if (redisAuthEnabled) {
            redisConfiguration.setPassword(redisPassword);
        }
        log.info("Created JedisConnectionFactory instance");
        return new JedisConnectionFactory(redisConfiguration);
    }

    @Bean
    public RedisTemplate<String, String> redisTemplateForToken(JedisConnectionFactory jedisConnectionFactory) {
        log.info("Creating instance of RedisTemplate<String, String> redis cache template");
        RedisTemplate<String, String> template = new RedisTemplate<>();
        template.setConnectionFactory(jedisConnectionFactory);
        template.setDefaultSerializer(new StringRedisSerializer());
        log.info("Created instance of RedisTemplate for Location<String, String>");
        return template;
    }
    
    @Bean
    @Primary
    public RedisTemplate<String, Object> redisTemplate() {
        log.info("Creating instance of RedisTemplate<String, Object> redis cache template");
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(jedisConnectionFactory());
        template.setDefaultSerializer(new StringRedisSerializer());
        log.info("Created instance of RedisTemplate<String, Object>");
        return template;
    }
}

