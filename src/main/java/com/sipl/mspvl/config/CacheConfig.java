//package com.sipl.mspvl.config;
//
//import java.io.IOException;
//
//import org.springframework.cache.annotation.EnableCaching;
//import org.springframework.cache.ehcache.EhCacheCacheManager;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.core.io.ClassPathResource;
//
//import net.sf.ehcache.CacheException;
//import net.sf.ehcache.config.ConfigurationFactory;
//
//@Configuration
//@EnableCaching
//public class CacheConfig {
//
//    @Bean
//    public EhCacheCacheManager cacheManager() throws CacheException, IOException {
//        net.sf.ehcache.config.Configuration config = ConfigurationFactory.parseConfiguration(new ClassPathResource("ehcache.xml").getInputStream());
//        net.sf.ehcache.CacheManager cacheManager = net.sf.ehcache.CacheManager.newInstance(config);
//        return new EhCacheCacheManager(cacheManager);
//    }
//}