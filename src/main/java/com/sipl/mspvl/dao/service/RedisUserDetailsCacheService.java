package com.sipl.mspvl.dao.service;

import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

@Service
public class RedisUserDetailsCacheService implements UserDetailsCacheService {

	 private final RedisTemplate<String, String> redisTemplateForToken;
	 private final ValueOperations<String, String> valueOperations;

	    public RedisUserDetailsCacheService(RedisTemplate<String, String> redisTemplateForToken) {
	        this.redisTemplateForToken = redisTemplateForToken;
	        this.valueOperations = redisTemplateForToken.opsForValue();
	    }

	    @Override
	    public void put(String key, String value, long ttl) {
	        valueOperations.set(key, value, ttl, TimeUnit.SECONDS);
	    }

	    @Override
	    public String get(String key) {
	        return valueOperations.get(key);
	    }

	    @Override
	    public void remove(String key) {
	    	redisTemplateForToken.delete(key);
	    }

	    @Override
	    public boolean contains(String key) {
	        return redisTemplateForToken.hasKey(key);
	    }
}
