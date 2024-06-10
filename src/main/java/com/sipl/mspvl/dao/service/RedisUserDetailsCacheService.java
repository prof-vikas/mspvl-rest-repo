package com.sipl.mspvl.dao.service;

import java.time.Duration;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
    
    private static final String BLACKLIST_PREFIX = "blacklist_";

    @Autowired
    private ObjectMapper objectMapper;
    
    public RedisUserDetailsCacheService(RedisTemplate<String, String> redisTemplateForToken) {
        this.redisTemplateForToken = redisTemplateForToken;
        this.valueOperations = redisTemplateForToken.opsForValue();
    }

    
    public void put(String key, String value) {
        log.info("Putting key: {} with ttl: {} seconds", key);
        valueOperations.set(key, value);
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
		String pattern = userName + "_.*";
		Pattern regexPattern = Pattern.compile(pattern);
		log.info("Generated pattern for cache lookup: {}", pattern);
		Set<String> keys = redisTemplateForToken.keys(pattern);
		for (String key : keys) {
			log.info("Key {} ", key);
			Matcher matcher = regexPattern.matcher(key);
			if (matcher.matches()) {
				log.info("Key matching pattern found: {}", key);
				return key;
			}
		}
		return pattern;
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
	
    public void blacklistUserId(String userId, String token) {
    	redisTemplateForToken.opsForValue().set(BLACKLIST_PREFIX + userId, "true", Duration.ofMinutes(30));
    	 valueOperations.set(BLACKLIST_PREFIX + userId, token);
    }

    public void blacklistToken(String userId, String token) {
    	redisTemplateForToken.opsForValue().set(BLACKLIST_PREFIX + token, "true", Duration.ofMinutes(30));
    	 valueOperations.set(BLACKLIST_PREFIX + token, userId);
    }
    
    public boolean isBlacklisted(String userId, String token) {
        return redisTemplateForToken.hasKey(BLACKLIST_PREFIX + userId);
    }
    
    public boolean isBlacklistedToken(String userId, String token) {
        return redisTemplateForToken.hasKey(BLACKLIST_PREFIX + token);
    }
    
    public void removeFromBlacklist(String userID) {
    	redisTemplateForToken.delete(BLACKLIST_PREFIX + userID);
    }
    
    public void removeFromBlacklistToken(String token) {
    	redisTemplateForToken.delete(BLACKLIST_PREFIX + token);
    }
}
