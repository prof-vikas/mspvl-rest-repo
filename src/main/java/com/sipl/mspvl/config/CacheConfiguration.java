package com.sipl.mspvl.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.sipl.mspvl.dao.service.EhCacheService;
import com.sipl.mspvl.dao.service.RedisUserDetailsCacheService;
import com.sipl.mspvl.dao.service.UserDetailsCacheService;

import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class CacheConfiguration {


    @Autowired
    private RedisUserDetailsCacheService redisCacheService;

    @Autowired
    private EhCacheService ehCacheService;

    @Value("${cache.type}")
    public String cacheType;

    @Bean
    @Primary
    public UserDetailsCacheService cacheService() {
        log.info("Configuring cache service with cache.type: {}", cacheType);

        if ("redis".equalsIgnoreCase(cacheType)) {
            log.info("Using RedisCacheService for caching");
            return redisCacheService;
        } else {
            log.info("Using EhCacheService for caching");
            return ehCacheService;
        }
    }
}
