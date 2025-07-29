package com.sipl.mspvl.dao.controllers.impl;

import java.time.LocalDateTime;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sipl.mspvl.dao.controllers.JwtAuthencationController;
import com.sipl.mspvl.dao.entities.DeviceMaster;
import com.sipl.mspvl.dao.entities.User;
import com.sipl.mspvl.dao.entities.UserInterface;
import com.sipl.mspvl.dao.repositories.DeviceRepository;
import com.sipl.mspvl.dao.repositories.UserInterfaceRepository;
import com.sipl.mspvl.dao.repositories.UserRespository;
import com.sipl.mspvl.dtos.UserDto;
import com.sipl.mspvl.exception.CustomRuntimeException;
import com.sipl.mspvl.mappers.DeviceMasterMapper;
import com.sipl.mspvl.mappers.UserMapper;
import com.sipl.mspvl.request.JwtRequest;
import com.sipl.mspvl.response.JwtAuthResponse;
import com.sipl.mspvl.response.JwtTokenResponseDTO;
import com.sipl.mspvl.utilites.IncomingMessageParser;
import com.sipl.mspvl.utilites.JwtTokenHelper;
import com.sipl.mspvl.utilites.RedisUserDetailsCacheService;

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

	@Value("${session.timeout}")
	private long cachedTagExpiryTimeout;

	@Value("${maxWrongPasswordAttempts}")
	private Long maxWrongPasswordAttempts;

	@Value("${lockoutDurationMinutes}")
	private Long lockoutDurationMinutes;

	@Value("${project.name}")
	public String projectName;

	@Value("${session.timeout}")
	private long sessionTimeOut;
	
	@Value("${rbac.url}")
	private String rbacUrl;

	@Autowired
	private IncomingMessageParser incomingMessageParser;

	@Autowired
	private RedisUserDetailsCacheService redisUserDetailsCacheService;

	@Autowired
	private DeviceRepository deviceRepository;

	@Autowired
	private DeviceMasterMapper deviceMasterMapper;
	@Autowired
	private UserInterfaceRepository userInterfaceRepository;

	// TODO
	// change method name login
	// Changed object name to LoginRequest
	// change naming convention to userID
	// Remove userPassword
	@Override
	public ResponseEntity<JwtTokenResponseDTO> createAuthenticationToken(@RequestBody JwtRequest request, HttpServletRequest httpRequest) {
		// Load user details from the UserDetailsService
		try {
			log.info("Jwt Request is {} ", request);
			UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUserName());
			if (isUserLoggedIn(userDetails.getUsername())) {
				Long expirationTime = getUserCacheExpirationTime(userDetails.getUsername());
				String message;
				if (expirationTime > 60) {
					long minutes = expirationTime / 60;
					message = "User is already logged in from another device. Please logout first or wait for the session to expire "
							+ minutes + " minutes remaining.";

				} else {
					message = "User is already logged in from another device. Please logout first or wait for the session to expire "
							+ expirationTime + " seconds remaining.";
				}
				return new ResponseEntity<JwtTokenResponseDTO>(
                        new JwtTokenResponseDTO(message,
                                HttpStatus.UNAUTHORIZED, true, null),
                        HttpStatus.UNAUTHORIZED);
			}
			String clientIp = httpRequest.getRemoteAddr();
			String xForwardedFor = httpRequest.getHeader("X-Forwarded-For");
			if (xForwardedFor != null) {
				clientIp = xForwardedFor.split(",")[0];
			}
			log.info("clientIp is  {} ", clientIp);
			// Retrieve the user entity from the database
			Optional<User> optionalUser = userRespository.findByActiveUserName(request.getUserName());
			if (!optionalUser.isPresent()) {
				return new ResponseEntity<JwtTokenResponseDTO>(
                        new JwtTokenResponseDTO("Invalid UserName or Password..",
                                HttpStatus.UNAUTHORIZED, true, null),
                        HttpStatus.UNAUTHORIZED);
			}
			User user = optionalUser.get();
			if (isUserBlocked(user)) {
				return new ResponseEntity<JwtTokenResponseDTO>(
                        new JwtTokenResponseDTO("Your account is blocked until " + user.getAccountLockedUntil() + ". Please try again later.",
                                HttpStatus.UNAUTHORIZED, true, null),
                        HttpStatus.UNAUTHORIZED);
			}
			//TODO
			//Call RBAC
			String fullUrl = UriComponentsBuilder.fromHttpUrl(rbacUrl)
				    .queryParam("username", request.getUserName())
				    .queryParam("password", request.getPassword())
				    .toUriString();

				RestTemplate restTemplate = new RestTemplate();
				ResponseEntity<JwtTokenResponseDTO> response = restTemplate.getForEntity(fullUrl, JwtTokenResponseDTO.class);
				
		    	JwtAuthResponse jwtResponse = authenticate(request.getUserName(), request.getPassword(),
					optionalUser.get());

			if (user.getRole().getId() == 2 && Boolean.FALSE.equals(request.getIsHht())) {
				return new ResponseEntity<JwtTokenResponseDTO>(
                        new JwtTokenResponseDTO("User with this role cannot access the web URL. Please use the HHT device.",
                                HttpStatus.UNAUTHORIZED, true, null),
                        HttpStatus.UNAUTHORIZED);
			}

			if (!jwtResponse.isError()) {
				if (request.getCaptchaValue() != null) {
					if (!isCaptchaValid(request)) {
						return new ResponseEntity<JwtTokenResponseDTO>(
		                        new JwtTokenResponseDTO("Captcha is invalid",
		                                HttpStatus.OK, true, null),
		                        HttpStatus.OK);
					}
				}
//				storeUserSession(request.getUserName(), request);
				UserDto userDto = userMapper.mapUserToUserDto(user);

				// Handle optional Device Name for android

				String deviceName = request.getDeviceNameFromAndroid();
				if (deviceName != null) {
					log.info("deviceName" + deviceName);
					Optional<DeviceMaster> existingDevice = deviceRepository.findDeviceByNameAndroid(deviceName);
					log.info(" existingDevice" + existingDevice);
					if (existingDevice.isPresent()) {
						DeviceMaster deviceMaster = existingDevice.get();
						log.info("deviceMaster " + deviceMaster);
						if (deviceMaster.getIsApproved() != null && deviceMaster.getIsApproved()
								&& deviceMaster.getIsActive() != null && deviceMaster.getIsActive()) {

							deviceRepository.save(deviceMaster);
							request.setLastActivityTime(LocalDateTime.now());
							request.setCacheExpirationTime(LocalDateTime.now().plusMinutes(sessionTimeOut));
							userDto.setDeviceName(deviceMaster.getDeviceName());
							userDto.setPassword(null);
							updateRequestSessionForAndroid(user, deviceMaster.getDeviceName(), clientIp);
							storeUserSession(userDetails.getUsername(), request);
							return new ResponseEntity<JwtTokenResponseDTO>(
			                         new JwtTokenResponseDTO("Login successful", HttpStatus.OK, false,
			                        		 response.getBody().getUserDetailsWithMenuApiListDTO()),
			                         HttpStatus.OK);
						} else {
							return new ResponseEntity<JwtTokenResponseDTO>(
			                        new JwtTokenResponseDTO("Please get your " + deviceMaster.getDeviceName() + " approved from the admin.",
			                                HttpStatus.OK, true, null),
			                        HttpStatus.OK);
						}
					} else {
						DeviceMaster deviceMaster = new DeviceMaster();
						deviceMaster.setDeviceNameFromAndroid(deviceName);
						deviceMaster.setIsApproved(false);
						deviceMaster.setIsActive(false);
						try {
							deviceRepository.save(deviceMaster);
							DeviceMaster save = deviceRepository.save(deviceMaster);
							save.setDeviceName(projectName + "Device_" + save.getDeviceId());
							DeviceMaster saveDeviceId = deviceRepository.save(save);
							return new ResponseEntity<JwtTokenResponseDTO>(
			                        new JwtTokenResponseDTO("Please get your device "
											+ saveDeviceId.getDeviceName() + " approved from the admin.",
			                                HttpStatus.OK, true, null),
			                        HttpStatus.OK);
						} catch (DataIntegrityViolationException e) {
							return new ResponseEntity<JwtTokenResponseDTO>(
			                        new JwtTokenResponseDTO("Your Device id should be unique.",
			                                HttpStatus.CONFLICT, true, null),
			                        HttpStatus.CONFLICT);
						}
					}
				}
				updateRequestSession(request, user, clientIp);
				storeUserSession(userDetails.getUsername(), request);
				return new ResponseEntity<JwtTokenResponseDTO>(
                        new JwtTokenResponseDTO("Login successful", HttpStatus.OK, false,
                       		 response.getBody().getUserDetailsWithMenuApiListDTO()),
                        HttpStatus.OK);
			}
		} catch (BadCredentialsException | UsernameNotFoundException e) {
			log.error("UsernameNotFound Exception ", e);
			return new ResponseEntity<JwtTokenResponseDTO>(
                    new JwtTokenResponseDTO("Invalid UserName or Password",
                            HttpStatus.UNAUTHORIZED, true, null),
                    HttpStatus.UNAUTHORIZED);
		} catch (Exception e) {
			log.error("Exception ", e);
			return new ResponseEntity<JwtTokenResponseDTO>(
                    new JwtTokenResponseDTO("Exception " + e.getMessage(),
                            HttpStatus.UNAUTHORIZED, true, null),
                    HttpStatus.UNAUTHORIZED);
		}
		return new ResponseEntity<JwtTokenResponseDTO>(
                new JwtTokenResponseDTO("Invalid UserName or Password",
                        HttpStatus.UNAUTHORIZED, true, null),
                HttpStatus.UNAUTHORIZED);
	}

	private void updateRequestSessionForAndroid(User user, String deviceName, String clientIp) {
		UserInterface userInterface = new UserInterface();
		LocalDateTime now = LocalDateTime.now();
		// request.setLastActivityTime(now);
		userInterface.setLoginTime(now);
		userInterface.setUser(user);
		userInterface.setDeviceName(deviceName);
		userInterface.setIpAddress(clientIp);
		userInterfaceRepository.save(userInterface);
	}

	private void updateRequestSession(JwtRequest request, User user,String clientIp) {
		UserInterface userInterface = new UserInterface();
		LocalDateTime now = LocalDateTime.now();
		request.setLastActivityTime(now);
		userInterface.setLoginTime(now);
		userInterface.setIpAddress(clientIp);
		userInterface.setUser(user);
		request.setCacheExpirationTime(now.plusMinutes(sessionTimeOut));
		log.info("CacheExpirationTime" + request.getCacheExpirationTime());
		userInterfaceRepository.save(userInterface);
	}

	private boolean isUserBlocked(User user) {
		if (Boolean.TRUE.equals(user.getIsBlocked()) && user.getAccountLockedUntil() != null
				&& LocalDateTime.now().isBefore(user.getAccountLockedUntil())) {
			return true;
		}
		if (Boolean.TRUE.equals(user.getIsBlocked()) && user.getAccountLockedUntil() != null
				&& LocalDateTime.now().isAfter(user.getAccountLockedUntil())) {
			unblockUser(user);
		}
		return false;
	}

	private boolean isCaptchaValid(JwtRequest request) {
		if (request.getCaptchaValue() != null) {
			boolean isCaptchaValid = validateCaptchaValue(request.getUserName(), request.getCaptchaValue());
			String uniqueUserId = projectName + request.getUserName();
			redisUserDetailsCacheService.removeCaptcha(uniqueUserId + "_");
			if (!isCaptchaValid) {
				return false;
			} else {
				return true;
			}
		}
		throw new CustomRuntimeException("Captcha details not found ", HttpStatus.NOT_FOUND);
	}

	private void unblockUser(User user) {
		user.setIsBlocked(false);
		user.setWrongPasswordAttempts(0);
		user.setAccountLockedUntil(null);
		user.setBlockTime(null);
		userRespository.save(user);
	}

	private boolean validateCaptchaValue(String userName, String captchaValue) {
		log.info("Starting CAPTCHA validation for user: {}", userName);
		String uniqueUserId = projectName + userName;
		String captchaValueFromCache = redisUserDetailsCacheService.getCaptchaValue(uniqueUserId);
		log.info("Fetched CAPTCHA value from cache: '{}'", captchaValueFromCache);
		log.info("User-entered CAPTCHA value: '{}'", captchaValue);
		String captcha = uniqueUserId + "_" + captchaValue;
		if (captchaValueFromCache == null) {
			log.info("No CAPTCHA value found in cache for user: {}", userName);
			return false;
		}
		boolean isValid = captchaValueFromCache.trim().equals(captcha.trim());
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
		String uniqueUserId = projectName + userId;
		return redisUserDetailsCacheService.contains(uniqueUserId);
	}

	private Long getUserCacheExpirationTime(String userId) {
		String uniqueUserId = projectName + userId;
		Long expirationTimeInSeconds = redisUserDetailsCacheService.getExpire(uniqueUserId);
		return expirationTimeInSeconds;
	}

	private void storeUserSession(String userId, JwtRequest request) {
		try {
			String uniqueUserId = projectName + userId;
			// redisUserDetailsCacheService.putWithTimeout(uniqueUserId,
			// incomingMessageParser.parseObjectToJsonString(request),
			// cachedTagExpiryTimeout);
			redisUserDetailsCacheService.put(uniqueUserId, incomingMessageParser.parseObjectToJsonString(request));
		} catch (JsonProcessingException e) {
			throw new RuntimeException("Json parser error " + e.getMessage());
		}
	}

	public JwtRequest getJwtRequestFromCache(String key) {
		String uniqueUserId = projectName + key;
		return redisUserDetailsCacheService.getObjectFromCache(uniqueUserId, JwtRequest.class);
	}
}
