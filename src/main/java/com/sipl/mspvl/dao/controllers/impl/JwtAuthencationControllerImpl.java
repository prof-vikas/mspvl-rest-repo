package com.sipl.mspvl.dao.controllers.impl;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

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

	@Autowired
	private UserDetailsCacheService userDetailsCacheService;

	@Value("${cached.tag.expiry.timeout}")
	private Long cachedTagExpiryTimeout;

	@Value("${maxWrongPasswordAttempts}")
	private Long maxWrongPasswordAttempts;

	@Value("${lockoutDurationMinutes}")
	private Long lockoutDurationMinutes;



	
	@Override
	public JwtAuthResponse createAuthenticationToken(@RequestBody JwtRequest request) throws Exception {

		UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUserName());
		
		if(isUserLoggedIn(userDetails.getUsername())) {
			return new JwtAuthResponse(null, null,
					"User is already logged in from another device. Please logout first or wait for the session to expire.",
					HttpStatus.UNAUTHORIZED, true);
		}
		else {
		Optional<User> optionalUser = userRespository.findByUserIdForName(request.getUserName());
		if (optionalUser.isPresent() && optionalUser.get().isBlocked()
				&& LocalDateTime.now().isBefore(optionalUser.get().getAccountLockedUntil())) {
			return new JwtAuthResponse(null, null, "Your account is blocked until "
					+ optionalUser.get().getAccountLockedUntil() + ". Please try again later.", HttpStatus.UNAUTHORIZED,
					true);
		}

		int failedAttempts = optionalUser != null ? optionalUser.get().getWrongPasswordAttempts() : 0;

		if (authenticate(request.getUserName(), request.getPassword())) {

			User user = optionalUser.orElseThrow(() -> new UsernameNotFoundException("User not found"));
			user.setFailedLoginAttempts(0);
			userRespository.save(user);

			String token = jwtTokenHelper.generateToken(userDetails);
			storeUserSession(request.getUserName(),token);
			UserDto userDto = userMapper.mapUserToUserDto(user);

			return new JwtAuthResponse(token, userDto, "Authentication Successful", HttpStatus.OK, false);
		} else {

			failedAttempts++;
			if (optionalUser != null) {

				optionalUser.get().setWrongPasswordAttempts(failedAttempts);
			}

			if (failedAttempts >= maxWrongPasswordAttempts) {
				LocalDateTime lockTime = LocalDateTime.now();
				LocalDateTime unlockTime = lockTime.plusMinutes(lockoutDurationMinutes);

				User user = optionalUser.orElseThrow(() -> new UsernameNotFoundException("User not found"));
				user.setBlocked(true);
				user.setAccountLockedUntil(unlockTime);
				user.setBlockTime(lockTime);
				userRespository.save(user);

				return new JwtAuthResponse(null, null, "Your account is blocked for " + lockoutDurationMinutes
						+ " minutes due to multiple failed login attempts. Please try again after " + unlockTime + ".",
						HttpStatus.UNAUTHORIZED, true);
			} else {

				return new JwtAuthResponse(null, null,
						"Invalid UserName or Password. You have " + (maxWrongPasswordAttempts - failedAttempts)
								+ " attempts remaining before your account is blocked for " + lockoutDurationMinutes
								+ " minutes.",
						HttpStatus.UNAUTHORIZED, true);
			}
		}
		}
	}

	public boolean authenticate(String username, String password) {
		UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(username,
				password);
		try {
			authenticationManager.authenticate(authenticationToken);
			return true;
		} catch (BadCredentialsException e) {
			log.info("Invalid UserName or Password", e);
			return false;
		}
	}

	private boolean isUserLoggedIn(String userId) {
		return userDetailsCacheService.contains(userId);
	}

	private void removeUserSession(String userId) {
		userDetailsCacheService.remove(userId);
	}
	
	private void storeUserSession(String userId, String token) {
		userDetailsCacheService.put(userId, token);
	}

}
