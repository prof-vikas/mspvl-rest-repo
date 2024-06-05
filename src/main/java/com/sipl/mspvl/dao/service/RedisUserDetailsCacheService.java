//package com.sipl.mspvl.dao.service;
//
//import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.data.redis.core.ValueOperations;
//import org.springframework.stereotype.Service;
//
//import lombok.extern.slf4j.Slf4j;
//
//@Slf4j
//@Service
//@ConditionalOnProperty(name = "cache.type", havingValue = "redis")
//public class RedisUserDetailsCacheService implements UserDetailsCacheService {
//
//    private final RedisTemplate<String, String> redisTemplateForToken;
//    private final ValueOperations<String, String> valueOperations;
//
//    public RedisUserDetailsCacheService(RedisTemplate<String, String> redisTemplateForToken) {
//        this.redisTemplateForToken = redisTemplateForToken;
//        this.valueOperations = redisTemplateForToken.opsForValue();
//    }
//
//    @Override
//    public void put(String key, String value) {
//        log.info("Putting key: {} with ttl: {} seconds", key);
//        valueOperations.set(key, value);
//    }
//
//    @Override
//    public String get(String key) {
//        log.info("Getting value for key: {}", key);
//        return valueOperations.get(key);
//    }
//
//    @Override
//    public void remove(String key) {
//        log.info("Removing key: {}", key);
//        redisTemplateForToken.delete(key);
//    }
//
//    @Override
//    public boolean contains(String key) {
//        log.info("Checking if key: {} exists", key);
//        return redisTemplateForToken.hasKey(key);
//    }
//}
