package com.sipl.mspvl.dao.controllers.impl;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import javax.naming.AuthenticationException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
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
import com.sipl.mspvl.config.CacheServiceConfig;
import com.sipl.mspvl.dao.controllers.JwtAuthencationController;
import com.sipl.mspvl.dao.entities.DeviceMaster;
import com.sipl.mspvl.dao.entities.User;
import com.sipl.mspvl.dao.repositories.DeviceRepository;
import com.sipl.mspvl.dao.repositories.UserRespository;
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
	static int counter = 0;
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

	@Autowired
	private CacheServiceConfig cacheServiceConfig;

	@Value("${cached.tag.expiry.timeout}")
	private Long cachedTagExpiryTimeout;

	@Value("${maxWrongPasswordAttempts}")
	private Long maxWrongPasswordAttempts;

	@Value("${lockoutDurationMinutes}")
	private Long lockoutDurationMinutes;

	@Autowired
	private IncomingMessageParser incomingMessageParser;

	@Autowired
	private DeviceRepository deviceRepository;

	// TODO
	// change method name login
	// Changed object name to LoginRequest
	// change naming convention to userID
	// Remove userPassword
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
			if (Boolean.TRUE.equals(user.isBlocked()) && user.getAccountLockedUntil() != null
					&& LocalDateTime.now().isBefore(user.getAccountLockedUntil())) {
				return new JwtAuthResponse(null, null,
						"Your account is blocked until " + user.getAccountLockedUntil() + ". Please try again later.",
						HttpStatus.UNAUTHORIZED, true);
			} else if (Boolean.TRUE.equals(user.isBlocked()) && user.getAccountLockedUntil() != null
					&& LocalDateTime.now().isAfter(user.getAccountLockedUntil())) {
				// Unblock the user if the lockout duration has passed
				user.setBlocked(false);
				user.setWrongPasswordAttempts(0); // Reset failed login attempts
				user.setAccountLockedUntil(null);
				user.setBlockTime(null);
				userRespository.save(user);
			}
			// Authenticate the user
			JwtAuthResponse jwtResponse = authenticate(request.getUserName(), request.getPassword(),
					optionalUser.get());
			if (!jwtResponse.isError()) {
//				if (request.getCaptchaValue() != null) {
//					boolean isCaptchaValid = validateCaptchaValue(request.getUserName(), request.getCaptchaValue());
//					if (isCaptchaValid) {
//						return new JwtAuthResponse(null, null, "Captchs is invalid", HttpStatus.UNAUTHORIZED, true);
//					}
//				}
				String token = this.jwtTokenHelper.generateToken(userDetails);
//				request.setLastActivityTime(LocalDateTime.now());
				request.setPassword(null);
				storeUserSession(request.getUserName(), request.getUserName(), request);
				UserDto userDto = userMapper.mapUserToUserDto(user);
				userDto.setPassword(null);

				// Handle optional Device Name for android

				String deviceName = request.getDeviceName();
				if (deviceName != null) {

					Optional<DeviceMaster> existingDevice = deviceRepository.findDeviceByNameAndroid(deviceName);
					if (existingDevice.isPresent()) {
						DeviceMaster deviceMaster = existingDevice.get();

						if (deviceMaster.getIsApproved() != null && deviceMaster.getIsApproved()
								&& deviceMaster.getIsActive() != null && deviceMaster.getIsActive()) {

							deviceRepository.save(deviceMaster); 

							return new JwtAuthResponse(token, userDto, "Authentication successful", HttpStatus.OK,
									false);
						} else {
							return new JwtAuthResponse(null, null, "Please get your device approved from the admin.",
									HttpStatus.OK, false);
						}
					} else {

						String deviceNameForBackend = generateUniqueDeviceName(deviceName);
						DeviceMaster deviceMaster = new DeviceMaster();
						deviceMaster.setDeviceNameFromAndroid(deviceName);
						deviceMaster.setDeviceName(deviceNameForBackend);
						deviceMaster.setIsApproved(false);

						try {
							deviceRepository.save(deviceMaster);							
							return new JwtAuthResponse(null, null, "Please get your device approved from the admin.",
									HttpStatus.OK, false);
						} catch (DataIntegrityViolationException e) {

							return new JwtAuthResponse(null, null, "Device name already exists.", HttpStatus.CONFLICT,
									false);
						}
					}
				}
				return new JwtAuthResponse(token, userDto, "Authentication successful", HttpStatus.OK, false);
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

	private String generateUniqueDeviceName(String baseDeviceName) {

		String deviceNameForBackend = "MSPVL_Device";
		if (counter > 0) {
			deviceNameForBackend += "-" + counter;
		}
		counter++;
		return deviceNameForBackend;

	}

	private boolean validateCaptchaValue(String userName, String captchaValue) {
		log.info("Starting CAPTCHA validation for user: {}", userName);
		String pattern = userName + "_.*";
		log.info("Generated pattern for cache lookup: {}", pattern);
		String captchaValueFromCache = cacheServiceConfig.fetchKeyByPattern(pattern);
		log.info("Fetched CAPTCHA value from cache: {}", captchaValueFromCache);
		if (captchaValueFromCache == null) {
			log.info("No CAPTCHA value found in cache for pattern: {}", pattern);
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
			return new JwtAuthResponse(null, null, null, HttpStatus.OK, false);
		} catch (BadCredentialsException e) {
			log.error("Invalid UserName or Password", e);
			int failedAttempts = user.getWrongPasswordAttempts() != null ? user.getWrongPasswordAttempts() + 1 : 1;
			user.setWrongPasswordAttempts(failedAttempts);
			if (failedAttempts >= maxWrongPasswordAttempts) {
				LocalDateTime lockTime = LocalDateTime.now();
				LocalDateTime unlockTime = lockTime.plusMinutes(lockoutDurationMinutes);
				user.setBlocked(true);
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
		return cacheServiceConfig.isKeyInCache(userId);
	}

	private void removeUserSession(String userId) {
		cacheServiceConfig.evictKeyFromCache(userId);
	}

	private void storeUserSession(String userId, String cacheName, JwtRequest request) {
		try {
			cacheServiceConfig.putValueInCache(cacheName, userId,
					incomingMessageParser.parseObjectToJsonString(request));
		} catch (JsonProcessingException e) {
			throw new RuntimeException("Json parser error " + e.getMessage());
		}
	}

	public JwtRequest getJwtRequestFromCache(String key) {
		return cacheServiceConfig.getValueFromCache(key, key, JwtRequest.class);
	}

	@Override
	public JwtRequest getJwtRequest(String cacheKey) {
		return cacheServiceConfig.getValueFromCache(cacheKey, cacheKey, JwtRequest.class);

	}
}
