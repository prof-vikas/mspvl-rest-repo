package com.sipl.mspvl.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CacheServiceConfig {
	
	@Autowired
	private CacheManager cacheManager;
	
	@Autowired
    private ObjectMapper objectMapper;

	    public boolean isKeyInCache(String key) {
	        for (String cacheName : cacheManager.getCacheNames()) {
	            Cache cache = cacheManager.getCache(cacheName);
	            if (cache != null && cache.get(key) != null) {
	                return true;
	            }
	        }
	        return false;
	    }
	    
	    public boolean fetchUserDetailsFromCache(String key) {
	        for (String cacheName : cacheManager.getCacheNames()) {
	            Cache cache = cacheManager.getCache(cacheName);
	            if (cache != null && cache.get(key) != null) {
	                return true;
	            }
	        }
	        return false;
	    }

	    public void evictKeyFromCache(String key) {
	        for (String cacheName : cacheManager.getCacheNames()) {
	            Cache cache = cacheManager.getCache(cacheName);
	            if (cache != null) {
	                cache.evict(key);
	            }
	        }
	    }

	    public void putValueInCache(String cacheName, String key, String value) {
	        Cache cache = cacheManager.getCache(cacheName);
	        if (cache != null) {
	            log.info("Putting value into cache: cacheName={}, key={}, value={}", cacheName, key, value);
	            cache.put(key, value);
	            log.info("Value successfully put into cache");
	        } else {
	            log.warn("Cache with name '{}' not found", cacheName);
	        }
	    }
	    
	    public <T> T getValueFromCache(String cacheName, String key, Class<T> type) {
	        Cache cache = cacheManager.getCache(cacheName);
	        if (cache != null) {
	            Cache.ValueWrapper valueWrapper = cache.get(key);
	            if (valueWrapper != null) {
	                Object value = valueWrapper.get();
	                if (value != null) {
	                    try {
	                        T object = objectMapper.readValue(value.toString(), type);
	                        log.info("Retrieved value from cache: cacheName={}, key={}, value={}", cacheName, key, object);
	                        return object;
	                    } catch (Exception e) {
	                        log.error("Error deserializing value from JSON: {}", e.getMessage(), e);
	                    }
	                } else {
	                    log.info("No value found in cache for key: {}", key);
	                }
	            } else {
	                log.info("No entry found in cache for key: {}", key);
	            }
	        } else {
	            log.warn("Cache with name '{}' not found", cacheName);
	        }
	        return null;
	    }
}
