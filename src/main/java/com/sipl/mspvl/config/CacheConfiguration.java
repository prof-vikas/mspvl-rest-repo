package com.sipl.mspvl.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.sipl.mspvl.dao.service.EhCacheService;
import com.sipl.mspvl.dao.service.RedisUserDetailsCacheService;
import com.sipl.mspvl.dao.service.UserDetailsCacheService;

@Configuration
public class CacheConfiguration {

    @Autowired
    private RedisUserDetailsCacheService redisCacheService;

    @Autowired
    private EhCacheService ehCacheService;
    
	@Value("${cache.type")
	public String cacheType;

    @Bean
    @Primary
    public UserDetailsCacheService cacheService() {
        if ("redis".equalsIgnoreCase(cacheType)) {
            return redisCacheService;
        } else {
            return ehCacheService;
        }
    }
}
