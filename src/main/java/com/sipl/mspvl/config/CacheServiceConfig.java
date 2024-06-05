package com.sipl.mspvl.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

@Service
public class CacheServiceConfig {
	  @Autowired
	    private CacheManager cacheManager;

	    public boolean isKeyInCache(String key) {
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

	    public void putValueInCache(String cacheName, String key, Object value) {
	        Cache cache = cacheManager.getCache(cacheName);
	        if (cache != null) {
	            cache.put(key, value);
	        }
	    }
}
