//package com.sipl.mspvl.config;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.context.annotation.Primary;
//
//import com.sipl.mspvl.dao.service.EhCacheService;
//import com.sipl.mspvl.dao.service.RedisUserDetailsCacheService;
//import com.sipl.mspvl.dao.service.UserDetailsCacheService;
//
//import lombok.extern.slf4j.Slf4j;
//
//@Configuration
//@Slf4j
//public class CacheConfiguration {
//
//    @Autowired(required = false)
//    private RedisUserDetailsCacheService redisCacheService;
//
//    @Autowired(required = false)
//    private EhCacheService ehCacheService;
//
//
//	@Bean
//	@Primary
//	@ConditionalOnProperty(name = "cache.type", havingValue = "redis")
//	public UserDetailsCacheService redisCacheService() {
//		log.info("Using RedisCacheService for caching");
//		return redisCacheService;
//	}
//
//	@Bean
//	@Primary
//	@ConditionalOnProperty(name = "cache.type", havingValue = "ehcache", matchIfMissing = true)
//	public UserDetailsCacheService ehCacheService() {
//		log.info("Using EhCacheService for caching");
//		return ehCacheService;
//	}
//}
