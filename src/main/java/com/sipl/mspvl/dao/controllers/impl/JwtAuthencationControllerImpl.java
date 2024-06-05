package com.sipl.mspvl.dao.controllers.impl;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import com.sipl.mspvl.config.CacheServiceConfig;
import com.sipl.mspvl.dao.controllers.JwtAuthencationController;
import com.sipl.mspvl.dao.entities.User;
import com.sipl.mspvl.dao.repositories.UserRespository;
import com.sipl.mspvl.dao.service.UserDetailsCacheService;
import com.sipl.mspvl.dtos.UserDto;
import com.sipl.mspvl.mappers.UserMapper;
import com.sipl.mspvl.request.JwtRequest;
import com.sipl.mspvl.response.JwtAuthResponse;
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
	
	@Autowired
	private CacheServiceConfig cacheServiceConfig;

	@Value("${cached.tag.expiry.timeout}")
	private Long cachedTagExpiryTimeout;

	@Value("${maxWrongPasswordAttempts}")
	private Long maxWrongPasswordAttempts;

	@Value("${lockoutDurationMinutes}")
	private Long lockoutDurationMinutes;

	
	//TODO
	//change method name login
	//Changed object name to LoginRequest
	//change naming convention to userID
	//Remove userPassword
	@Override
	public JwtAuthResponse createAuthenticationToken(@RequestBody JwtRequest request) throws Exception {
	    // Load user details from the UserDetailsService
	    try {
			UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUserName());
			// Check if the user is already logged in
			if (isUserLoggedIn(userDetails.getUsername())) {
			    return new JwtAuthResponse(null, null,
			            "User is already logged in from another device. Please logout first or wait for the session to expire.",
			            HttpStatus.UNAUTHORIZED, true);
			}
			// Retrieve the user entity from the database
			Optional<User> optionalUser = userRespository.findByActiveUserName(request.getUserName());
			if (!optionalUser.isPresent()) {
				 return new JwtAuthResponse(null, null,
		                    "Invalid UserName or Password..",
		                    HttpStatus.UNAUTHORIZED, true);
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
				JwtAuthResponse jwtResponse =authenticate(request.getUserName(), request.getPassword(),optionalUser.get());
			    if (!jwtResponse.isError()) {
			        String token = this.jwtTokenHelper.generateToken(userDetails);
			        storeUserSession(request.getUserName(), token,"request.getUserName()");
			        // Map the user entity to UserDto
			        UserDto userDto = userMapper.mapUserToUserDto(user);
			        userDto.setPassword(null);
			        return new JwtAuthResponse(token, userDto, "Authentication Successful", HttpStatus.OK, false);
			    } else {
			        // Handle failed authentication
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
			                    HttpStatus.UNAUTHORIZED, false);
			        } else {
			            userRespository.save(user);
			            return new JwtAuthResponse(null, null,
			                    "Invalid UserName or Password. You have " + (maxWrongPasswordAttempts - failedAttempts)
			                            + " attempts remaining before your account is blocked for " + lockoutDurationMinutes
			                            + " minutes.",
			                    HttpStatus.UNAUTHORIZED, true);
			        }
			    }
		}
	    catch (BadCredentialsException | UsernameNotFoundException e) {
			log.error("UsernameNotFound Exception ",e);
			 return new JwtAuthResponse(null, null,
	                    "Invalid UserName or Password",
	                    HttpStatus.UNAUTHORIZED, true);
			  
		}
	    catch (Exception e) {
			log.error("Exception ",e);
			 return new JwtAuthResponse(null, null,
	                    "Exception "+e.getMessage(),
	                    HttpStatus.UNAUTHORIZED, true);
		}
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
	
	private void storeUserSession(String userId, String token,String cacheName) {
		cacheServiceConfig.putValueInCache(cacheName, userId, token);
	}
}
