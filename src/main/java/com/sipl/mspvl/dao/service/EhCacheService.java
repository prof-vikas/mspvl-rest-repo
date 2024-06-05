//package com.sipl.mspvl.dao.service;
//
//import org.ehcache.Cache;
//import org.ehcache.CacheManager;
//import org.ehcache.config.builders.CacheConfigurationBuilder;
//import org.ehcache.config.builders.ResourcePoolsBuilder;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.stereotype.Service;
//
//import lombok.extern.slf4j.Slf4j;
//
//@Service
//@Slf4j
//public class EhCacheService implements UserDetailsCacheService {
//    private final CacheManager cacheManager;
//    private final Cache<String, String> cache;
//
//    @Autowired
//    public EhCacheService(@Qualifier("ehCacheManager") CacheManager cacheManager) {
//        this.cacheManager = cacheManager;
//        this.cache = cacheManager.createCache("userCache",
//                CacheConfigurationBuilder.newCacheConfigurationBuilder(
//                    String.class, String.class, ResourcePoolsBuilder.heap(100))
//        );
//        log.info("EhCacheService initialized with userCache");
//    }
//    
//    @Override
//    public void put(String key, String value) {
//        cache.put(key, value);
//    }
//
//    @Override
//    public String get(String key) {
//        return cache.get(key);
//    }
//
//    @Override
//    public void remove(String key) {
//        cache.remove(key);
//    }
//
//    @Override
//    public boolean contains(String key) {
//        return cache.containsKey(key);
//    }
//}
