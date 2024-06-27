package com.sipl.mspvl.utilites;

import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RedisUserDetailsCacheService {

    private final RedisTemplate<String, String> redisTemplateForToken;
    private final ValueOperations<String, String> valueOperations;
    

    @Autowired
    private ObjectMapper objectMapper;
    
    public RedisUserDetailsCacheService(RedisTemplate<String, String> redisTemplateForToken) {
        this.redisTemplateForToken = redisTemplateForToken;
        this.valueOperations = redisTemplateForToken.opsForValue();
    }

    
    public void putWithTimeout(String key, String value, long timeoutMinutes) {
    	redisTemplateForToken.opsForValue().set(key, value, timeoutMinutes, TimeUnit.SECONDS);
    }
    
    public void put(String key, String value) {
    	redisTemplateForToken.opsForValue().set(key, value);
    }


    
    public String get(String key) {
        log.info("Getting value for key: {}", key);
        return valueOperations.get(key);
    }

    
    public void remove(String key) {
        log.info("Removing key: {}", key);
        redisTemplateForToken.delete(key);
    }

    
    public boolean contains(String key) {
        log.info("Checking if key: {} exists", key);
        return redisTemplateForToken.hasKey(key);
    }
    
    
	public String getCaptchaValue(String userName) {
		log.info("Starting CAPTCHA validation for user: {}", userName);
		String pattern = userName + "_*";
		log.info("Generated pattern for cache lookup: {}", pattern);
		Set<String> keys = redisTemplateForToken.keys(pattern);
		for (String key : keys) {
			log.info("Key {} ", key);
				log.info("Key matching pattern found: {}", key);
				return key;
		}
		return null;
	}
	
	public <T> T getObjectFromCache(String key, Class<T> clazz) {
		log.info("Getting value for key: {} and converting to object of type: {}", key, clazz.getSimpleName());
		String jsonString = valueOperations.get(key);
		if (jsonString != null) {
			try {
				return objectMapper.readValue(jsonString, clazz);
			} catch (Exception e) {
				log.error("Error converting JSON string to object: {}", e.getMessage());
			}
		}
		return null;
	}
	
	public void removeCaptcha(String pattern) {
		log.info("Removing keys with pattern: {}", pattern);
		Set<String> keys = redisTemplateForToken.keys(pattern + "*");
		for (String key : keys) {
			log.info("Removed key: {}", key);
			boolean isCaptchadeleted = redisTemplateForToken.delete(key);
			log.info("Is Captcha deleted {} ", isCaptchadeleted);
		}
	}
}

