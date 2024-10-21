package com.sipl.mspvl.utilites;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sipl.mspvl.exception.SelfBlockException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RedisUserDetailsCacheService {

	@Value("${project.name}")
	public String projectName;

	private final RedisTemplate<String, String> redisTemplateForToken;
	private final ValueOperations<String, String> valueOperations;

	@Autowired
	private ObjectMapper objectMapper;

	public RedisUserDetailsCacheService(RedisTemplate<String, String> redisTemplateForToken) {
		this.redisTemplateForToken = redisTemplateForToken;
		this.valueOperations = redisTemplateForToken.opsForValue();
	}

	public boolean isUserBlocked(String key) {
		String blockedKey = "Blocked_" + key;
		log.info("Checking if user {} is blocked with key {}", key, blockedKey);
		Boolean hasKey = redisTemplateForToken.hasKey(blockedKey);
		if (Boolean.TRUE.equals(hasKey)) {

			log.info("Blocked key {} exists with value: {}", blockedKey);

			return true;

		} else {
			log.info("Blocked key {} does not exist.", blockedKey);
		}
		return false;
	}

	public void blockUser(String requesterUserId, String key) {
		if (requesterUserId.equals(key)) {
			log.info("User {} attempted to block themselves.", requesterUserId);
			throw new SelfBlockException("You don't have access to block yourself.", HttpStatus.FORBIDDEN);
		}

		String blockedKey = "Blocked_" + key;
		valueOperations.set(blockedKey, key);
		log.info("Blocked key {} has been set for user {}.", blockedKey, key);

		Boolean isDeleted = valueOperations.getOperations().delete(key);
		if (isDeleted != null && isDeleted) {
			log.info("User {} has been blocked and their session data has been removed from cache.", key);
		} else {
			log.warn("Failed to remove session data for user {} from cache.", key);
		}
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

	public List<String> getLoggedInUsers() {
		log.info("Getting list of logged in users for project {} from Redis", projectName);
		Set<String> keys = redisTemplateForToken.keys(projectName + "*");
		List<String> loggedInUsers = new ArrayList<>();
		for (String key : keys) {
			if (key.startsWith(projectName)) {
				String username = key.replace(projectName, "");
				loggedInUsers.add(username);
			}
		}
		log.info("Retrieved {} logged in users for project {} from Redis", loggedInUsers.size(), projectName);
		return loggedInUsers;
	}

	public boolean isTokenBlacklisted(String uniqueUserId) {
		return redisTemplateForToken.hasKey(uniqueUserId);
	}

	public void logoutUser(String userId) {
		String keyPattern = projectName + userId + "*";
		removeCaptcha(keyPattern);
		String uniqueUserId = projectName + userId;
		remove(uniqueUserId);
	}

	public Long getExpire(String key) {
		return redisTemplateForToken.getExpire(key, TimeUnit.SECONDS);
	}

	public void deleteFromCache(String key) {
		redisTemplateForToken.delete(key);
		String blockedKey = "Blocked_" + key;
		redisTemplateForToken.delete(blockedKey);
		String userCacheKey = "Blocked_" +projectName + key;
		redisTemplateForToken.delete(projectName+userCacheKey);
		log.info("Cleared session data and block key for user: {}", key);
	}
}
