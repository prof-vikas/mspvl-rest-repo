package com.sipl.mspvl.dao.controllers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import com.sipl.mspvl.dao.controllers.JwtAuthencationController;
import com.sipl.mspvl.dao.entities.User;
import com.sipl.mspvl.dao.repositories.UserRespository;
import com.sipl.mspvl.dtos.UserDto;
import com.sipl.mspvl.mappers.UserMapper;
import com.sipl.mspvl.request.JwtRequest;
import com.sipl.mspvl.response.JwtAuthResponse;
import com.sipl.mspvl.utilites.JwtTokenHelper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service

public class JwtAuthencationControllerImpl  implements JwtAuthencationController {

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

	@Override
	public JwtAuthResponse createAuthenticationToken(@RequestBody JwtRequest request) throws Exception {
		log.info("<<Inside method createAuthenticationToken>>");
		if (authenticate(request.getUserName(), request.getPassword())) {
			UserDetails userDetails = this.userDetailsService.loadUserByUsername(request.getUserName());
			String token = this.jwtTokenHelper.generateToken(userDetails);
			User user = userRespository.findByUserId(request.getUserName());
			UserDto userDto = userMapper.mapUserToUserDto(user);
			userDto.setPassword(null);
			return new JwtAuthResponse(token, userDto, "Authentication Successful", HttpStatus.OK, false);
		} else {
			return new JwtAuthResponse(null, null, "Invalid UserName or Password", HttpStatus.UNAUTHORIZED, true);
		}

	}

	public boolean authenticate(String username, String password) {
		UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(username,
				password);
		try {
			this.authenticationManager.authenticate(authenticationToken);
			return true;
		} catch (BadCredentialsException e) {
			log.info("Invalid UserName or Password", e);
			return false;
		}
	}


}
