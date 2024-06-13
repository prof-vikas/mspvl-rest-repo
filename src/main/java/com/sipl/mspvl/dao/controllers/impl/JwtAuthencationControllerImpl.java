package com.sipl.mspvl.dao.controllers.impl;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sipl.mspvl.dao.controllers.JwtAuthencationController;
import com.sipl.mspvl.dao.entities.User;
import com.sipl.mspvl.dao.repositories.UserRespository;
import com.sipl.mspvl.dao.service.RedisUserDetailsCacheService;
import com.sipl.mspvl.dtos.UserDto;
import com.sipl.mspvl.mappers.UserMapper;
import com.sipl.mspvl.request.JwtRequest;
import com.sipl.mspvl.response.JwtAuthResponse;
import com.sipl.mspvl.utilites.IncomingMessageParser;
import com.sipl.mspvl.utilites.JwtTokenHelper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class JwtAuthencationControllerImpl implements JwtAuthencationController {

	@Autowired
	private JwtTokenHelper jwtTokenHelper;
	

	@Autowired
	private UserDetailsService userDetailsService;

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private UserRespository userRespository;
	
	
	@Autowired
	private UserMapper userMapper;

//	@Autowired
//	private UserDetailsCacheService userDetailsCacheService;
	
//	@Autowired
//	private CacheServiceConfig cacheServiceConfig;

	@Value("${session.timeout}")
	private Long cachedTagExpiryTimeout;

	@Value("${maxWrongPasswordAttempts}")
	private Long maxWrongPasswordAttempts;

	@Value("${lockoutDurationMinutes}")
	private Long lockoutDurationMinutes;
	
    @Value("${project.name}")
    public String projectName;
	
	@Autowired
	private IncomingMessageParser incomingMessageParser;
	
	@Autowired
	private RedisUserDetailsCacheService redisUserDetailsCacheService;
	
	@Autowired
	private final RedisTemplate<String, Object> redisTemplateForToken;

	public JwtAuthencationControllerImpl(RedisTemplate<String, Object> redisTemplate) {
		this.redisTemplateForToken = redisTemplate;
	}
	
	//TODO
	//change method name login
	//Changed object name to LoginRequest
	//change naming convention to userID
	//Remove userPassword
	@Override
	public JwtAuthResponse createAuthenticationToken(@RequestBody JwtRequest request) {
		// Load user details from the UserDetailsService
		try {
			UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUserName());
			JwtRequest jwtRequest = getJwtRequestFromCache(userDetails.getUsername());
			if (isUserLoggedIn(userDetails.getUsername())) {
				return new JwtAuthResponse(null, null,
						"User is already logged in from another device. Please logout first or wait for the session to expire.",
						HttpStatus.UNAUTHORIZED, true);
			}
			// Retrieve the user entity from the database
			Optional<User> optionalUser = userRespository.findByActiveUserName(request.getUserName());
			if (!optionalUser.isPresent()) {
				return new JwtAuthResponse(null, null, "Invalid UserName or Password..", HttpStatus.UNAUTHORIZED, true);
			}
			User user = optionalUser.get();
			// Check if the user is blocked and if the lockout duration has passed
			if (Boolean.TRUE.equals(user.getIsBlocked()) && user.getAccountLockedUntil() != null
					&& LocalDateTime.now().isBefore(user.getAccountLockedUntil())) {
				return new JwtAuthResponse(null, null,
						"Your account is blocked until " + user.getAccountLockedUntil() + ". Please try again later.",
						HttpStatus.UNAUTHORIZED, true);
			} else if (Boolean.TRUE.equals(user.getIsBlocked()) && user.getAccountLockedUntil() != null
					&& LocalDateTime.now().isAfter(user.getAccountLockedUntil())) {
				// Unblock the user if the lockout duration has passed
				user.setIsBlocked(false);
				user.setWrongPasswordAttempts(0); // Reset failed login attempts
				user.setAccountLockedUntil(null);
				user.setBlockTime(null);
				userRespository.save(user);
			}
			// Authenticate the user
			JwtAuthResponse jwtResponse = authenticate(request.getUserName(), request.getPassword(),
					optionalUser.get());
			if (!jwtResponse.isError()) {
				if (request.getCaptchaValue() != null) {
					boolean isCaptchaValid=validateCaptchaValue(request.getUserName(), request.getCaptchaValue());
					if(!isCaptchaValid) {
						return new JwtAuthResponse(null, null, "Captcha is invalid", HttpStatus.UNAUTHORIZED, true); 
					}
				}
				String uniqueUserId=projectName+request.getUserName();
		        log.info("Captcha Token to delete {} ", uniqueUserId);
		        redisUserDetailsCacheService.remove(uniqueUserId + "_");
				String token = this.jwtTokenHelper.generateToken(userDetails);
				request.setLastActivityTime(LocalDateTime.now());
				request.setCacheExpirationTime(LocalDateTime.now());
				request.setPassword(null);
				storeUserSession(request.getUserName(),request.getUserName() , request);
				UserDto userDto = userMapper.mapUserToUserDto(user);
				userDto.setPassword(null);
				return new JwtAuthResponse(token, userDto, "Authentication 	", HttpStatus.OK, false);
			}
		} catch (BadCredentialsException | UsernameNotFoundException e) {
			log.error("UsernameNotFound Exception ", e);
			return new JwtAuthResponse(null, null, "Invalid UserName or Password", HttpStatus.UNAUTHORIZED, true);
		} catch (Exception e) {
			log.error("Exception ", e);
			return new JwtAuthResponse(null, null, "Exception " + e.getMessage(), HttpStatus.UNAUTHORIZED, true);
		}
		return new JwtAuthResponse(null, null, "Invalid UserName or Password", HttpStatus.UNAUTHORIZED, true);
	}

	private boolean validateCaptchaValue(String userName, String captchaValue) {
		log.info("Starting CAPTCHA validation for user: {}", userName);
//		String pattern = userName + "_.*";
		String uniqueUserId=projectName+userName;
		String captchaValueFromCache = redisUserDetailsCacheService.getCaptchaValue(uniqueUserId);
		log.info("Fetched CAPTCHA value from cache: {}", captchaValueFromCache);
		if (captchaValueFromCache == null) {
			log.info("No CAPTCHA value found in cache for pattern: {}", userName);
			return false;
		}
		boolean isValid = captchaValueFromCache.contains(captchaValue);
		log.info("CAPTCHA validation result for user {}: {}", userName, isValid);
		return isValid;
	}

	private JwtAuthResponse authenticate(String username, String password, User user) throws Exception {
		UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(username,
				password);
		try {
			this.authenticationManager.authenticate(authenticationToken);
			 return new JwtAuthResponse(null, null, null,
					HttpStatus.OK, false);
		} catch (BadCredentialsException e) {
			log.error("Invalid UserName or Password", e);
			int failedAttempts = user.getWrongPasswordAttempts() != null ? user.getWrongPasswordAttempts() + 1 : 1;
			user.setWrongPasswordAttempts(failedAttempts);
			if (failedAttempts >= maxWrongPasswordAttempts) {
				LocalDateTime lockTime = LocalDateTime.now();
				LocalDateTime unlockTime = lockTime.plusMinutes(lockoutDurationMinutes);
				user.setIsBlocked(true);
				user.setAccountLockedUntil(unlockTime);
				user.setBlockTime(lockTime);
				userRespository.save(user);
				return new JwtAuthResponse(null, null, "Your account is blocked for " + lockoutDurationMinutes
						+ " minutes due to multiple failed login attempts. Please try again after " + unlockTime + ".",
						HttpStatus.UNAUTHORIZED, true);
			} else {
				userRespository.save(user);
				throw e;
			}
		}
	}

	private boolean isUserLoggedIn(String userId) {
		String uniqueUserId=projectName+userId;
		return redisUserDetailsCacheService.contains(uniqueUserId);
	}
	
	private void storeUserSession(String userId, String cacheName, JwtRequest request) {
		try {
			String uniqueUserId=projectName+userId;
			redisUserDetailsCacheService.putWithTimeout( uniqueUserId, incomingMessageParser.parseObjectToJsonString(request), cachedTagExpiryTimeout);
		//	redisUserDetailsCacheService.put(uniqueUserId, incomingMessageParser.parseObjectToJsonString(request));
		} catch (JsonProcessingException e) {
			throw new RuntimeException("Json parser error "+e.getMessage());
		}
	}
	
	public JwtRequest getJwtRequestFromCache(String key) {
		String uniqueUserId=projectName+key;
	    return redisUserDetailsCacheService.getObjectFromCache(uniqueUserId, JwtRequest.class);
	}
}