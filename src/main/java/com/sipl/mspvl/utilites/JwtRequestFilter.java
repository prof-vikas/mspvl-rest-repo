package com.sipl.mspvl.utilites;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.sipl.mspvl.dao.entities.DeviceMaster;
import com.sipl.mspvl.dao.entities.User;
import com.sipl.mspvl.dao.entities.UserInterface;
import com.sipl.mspvl.dao.repositories.DeviceRepository;
import com.sipl.mspvl.dao.repositories.UserRespository;
import com.sipl.mspvl.exception.CustomRuntimeException;
import com.sipl.mspvl.exception.DeviceNotApprovedException;
import com.sipl.mspvl.exception.SessionExpireException;
import com.sipl.mspvl.exception.UserBlockedException;
import com.sipl.mspvl.request.JwtRequest;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class JwtRequestFilter extends OncePerRequestFilter {

	@Autowired
	private DeviceRepository deviceRepository;

	@Autowired
	private UserDetailsService userDetailsService;

	@Autowired
	private JwtTokenHelper jwtTokenHelper;

	@Value("${jwt.token.prefix}")
	public String tokenPrefix;

	@Value("${project.name}")
	public String projectName;

	@Value("${session.timeout}")
	private long sessionTimeOut;

	@Value("${session-validity}")
	private long sessionValidity;

	@Value("${session.timeout.android}")
	private long sessionTimeoutAndroid;

	@Autowired
	@Qualifier("handlerExceptionResolver")
	private HandlerExceptionResolver resolver;

	@Autowired
	private IncomingMessageParser incomingMessageParser;

	@Autowired
	private UserRespository userRespository;

	@Autowired
	private RedisUserDetailsCacheService redisUserDetailsCacheService;

	private final RedisTemplate<String, String> redisTemplateForToken;

	public JwtRequestFilter(RedisTemplate<String, String> redisTemplateForToken) {
		this.redisTemplateForToken = redisTemplateForToken;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String requestToken = request.getHeader("Authorization");
		log.info("JwtRequestFilter - Request Token: {}", requestToken);
		String username = null;
		String token = null;
		String uniqueUserId = null;

		if (requestToken != null && requestToken.startsWith(tokenPrefix)) {
			token = requestToken.substring(tokenPrefix.length()).trim(); // Adjusted to use tokenPrefix length
			try {
				username = this.jwtTokenHelper.getUsernameFromToken(token);
				uniqueUserId = projectName + username;
				log.info("uniqueUserId from jwt request: " + uniqueUserId);
				if (redisUserDetailsCacheService.isUserBlocked(uniqueUserId)) {
					response.setStatus(HttpStatus.FORBIDDEN.value());
					throw new UserBlockedException(
							"You are blocked, please contact the admin or try logging in after some time.",
							HttpStatus.REQUEST_TIMEOUT);
				}

				String sessionExpiredKey = uniqueUserId + ":sessionExpired";
				Boolean isSessionExpired = redisTemplateForToken.hasKey(sessionExpiredKey);

				if (isSessionExpired != null && isSessionExpired) {
					log.info("Session already marked as expired.");
					filterChain.doFilter(request, response);
					return;
				}

				Optional<User> optionalUser = userRespository.findByActiveUserName(username);

				User user = optionalUser.get();
				if (user.getRole().getId() == 2) {
					log.info("Android user detected. Applying session timeout for Android users.");

					JwtRequest cachedValue = redisUserDetailsCacheService.getObjectFromCache(uniqueUserId,
							JwtRequest.class);

					if (cachedValue == null) {
						log.info("Cached session not found for the Android user.");
						throw new SessionExpireException("Your session has been expired.", HttpStatus.REQUEST_TIMEOUT);
					}

					LocalDateTime lastActivityTime = cachedValue.getLastActivityTime();
					LocalDateTime currentTime = LocalDateTime.now();
					long minutesDifference = ChronoUnit.MINUTES.between(lastActivityTime, currentTime);
					log.info("Time difference: {} minutes", minutesDifference);
					log.info("Android session timeout: {} minutes", sessionTimeoutAndroid);
					if (minutesDifference >= sessionTimeoutAndroid) {
						log.info("Session timeout for Android user: {}", minutesDifference);
						throw new CustomRuntimeException("Your Android session has expired. Please re-login.",
								HttpStatus.REQUEST_TIMEOUT);
					} else {
						cachedValue.setLastActivityTime(LocalDateTime.now());
						String userData = incomingMessageParser.parseObjectToJsonString(cachedValue);
						log.info("Updating cache for Android user with new session timeout.");
						redisUserDetailsCacheService.putWithTimeout(uniqueUserId, userData, sessionTimeoutAndroid);
					}
					String deviceName = cachedValue.getDeviceNameFromAndroid();
					if (deviceName != null) {
						log.info("DeviceName: {}", deviceName);
						Optional<DeviceMaster> existingDevice = deviceRepository.findByDeviceName(deviceName);
						if (existingDevice.isPresent()) {
							DeviceMaster deviceMaster = existingDevice.get();
							if (deviceMaster.getIsApproved() == null || !deviceMaster.getIsApproved()
									|| deviceMaster.getIsActive() == null || !deviceMaster.getIsActive()) {
								throw new DeviceNotApprovedException(
										"Your device has been rejeted, please contact the admin.",
										HttpStatus.FORBIDDEN);
							}
						}
					}
				} else {
					JwtRequest cachedValue = redisUserDetailsCacheService.getObjectFromCache(uniqueUserId,
							JwtRequest.class);
					UserInterface userInterface = new UserInterface();
					if (cachedValue == null) {
						log.info("getting value from cachedValue" + cachedValue);
						userInterface.setLogoutTime(LocalDateTime.now());
						throw new SessionExpireException("Your session has been expired.", HttpStatus.REQUEST_TIMEOUT);
					} else {
						log.info("getting value from cachedValue in else " + cachedValue);
						LocalDateTime lastActivityTime = cachedValue.getLastActivityTime();
						LocalDateTime currentTime = LocalDateTime.now();
						long minutesDifference = ChronoUnit.MINUTES.between(lastActivityTime, currentTime);
						log.info("time difference {}", minutesDifference);
						log.info("cacheTimeOut {}", sessionTimeOut);
						if (minutesDifference >= sessionTimeOut) {
							log.info("Session timeout: {}", minutesDifference);
							userInterface.setLoginTime(LocalDateTime.now());
							throw new CustomRuntimeException(
									"Due to inactivity your session has been expired please relogin",
									HttpStatus.REQUEST_TIMEOUT);
						} else {
							cachedValue.setLastActivityTime(LocalDateTime.now());
							String userData = incomingMessageParser.parseObjectToJsonString(cachedValue);
							log.info("UserData is {}", userData);
							redisUserDetailsCacheService.putWithTimeout(uniqueUserId, userData, sessionValidity);

						}

					}
				}
			} catch (IllegalArgumentException e) {
				log.info("JwtRequestFilter - Unable to get Jwt token", e);
			} catch (CustomRuntimeException e) {
				handleExpiredSession(request, response, username, token, uniqueUserId, e);
				return;
			} catch (UserBlockedException e) {
				handleBlockedUser(request, response, username, token, uniqueUserId, e);
				return;
			} catch (SessionExpireException e) {
				handleSessionExpireException(request, response, username, token, uniqueUserId, e);
				return;
			} catch (ExpiredJwtException e) {
				handleExpiredJwtToken(request, response, token, uniqueUserId, e);
				return;
			} catch (DeviceNotApprovedException e) {
				handleExpiredForDeviceNotApprovedException(request, response, token, uniqueUserId, e);
				return;
			} catch (MalformedJwtException e) {
				log.info("JwtRequestFilter - Invalid jwt", e);
			}
		} else {
			log.info("JwtRequestFilter - Jwt token does not begin with Bearer");
		}

		if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
			UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
			if (this.jwtTokenHelper.validateToken(token, userDetails)) {
				UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
						userDetails, null, userDetails.getAuthorities());
				usernamePasswordAuthenticationToken
						.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
				SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
			} else {
				log.info("JwtRequestFilter - Invalid jwt token");
			}
		} else {
			log.info("JwtRequestFilter - username is null or context is not null");
		}

		filterChain.doFilter(request, response);
	}

	private void handleBlockedUser(HttpServletRequest request, HttpServletResponse response, String username,
			String token, String uniqueUserId, UserBlockedException e) {
		log.info("JwtRequestFilter - User has been block", e);
		redisTemplateForToken.delete("Blocked_" + uniqueUserId);
		redisUserDetailsCacheService.remove(uniqueUserId);
		redisUserDetailsCacheService.removeCaptcha(uniqueUserId + "_");
		resolver.resolveException(request, response, null, e);
	}

	private void handleExpiredForDeviceNotApprovedException(HttpServletRequest request, HttpServletResponse response,
			String token, String uniqueUserId, DeviceNotApprovedException e) {
		log.info("Device Not Approved Exception - ", e);
		redisTemplateForToken.delete("Blocked_" + uniqueUserId);
		redisUserDetailsCacheService.remove(uniqueUserId);
		redisUserDetailsCacheService.removeCaptcha(uniqueUserId + "_");
		resolver.resolveException(request, response, null, e);
	}

	private void handleSessionExpireException(HttpServletRequest request, HttpServletResponse response, String username,
			String token, String uniqueUserId, SessionExpireException e) {
		log.info("Session Expire Exception", e);
		resolver.resolveException(request, response, null, e);
	}

	private void handleExpiredSession(HttpServletRequest request, HttpServletResponse response, String username,
			String token, String uniqueUserId, CustomRuntimeException e) {
		log.info("JwtRequestFilter - Your session has expired", e);
		redisUserDetailsCacheService.remove(uniqueUserId);
		redisUserDetailsCacheService.removeCaptcha(uniqueUserId + "_");
		resolver.resolveException(request, response, null, e);
	}

	private void handleExpiredJwtToken(HttpServletRequest request, HttpServletResponse response, String token,
			String uniqueUserId, ExpiredJwtException e) {
		log.info("JwtRequestFilter - Jwt token has expired", e);
		UserDetails userDetails = null;
		try {
			userDetails = userDetailsService.loadUserByUsername(this.jwtTokenHelper.getUsernameFromToken(token));
			response.setHeader("Renew Token", this.jwtTokenHelper.generateToken(userDetails));
		} catch (Exception ex) {
			log.error("Error generating new token", ex);
		}
		if (userDetails != null) {
			log.info("Token to delete {} ", projectName + userDetails.getUsername());
			redisUserDetailsCacheService.remove(projectName + userDetails.getUsername());
		}
		log.info("Captcha Token to delete {} ", uniqueUserId);
		redisUserDetailsCacheService.removeCaptcha(uniqueUserId + "_");
		resolver.resolveException(request, response, null, e);
	}
}
