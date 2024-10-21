package com.sipl.mspvl.dao.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.sipl.msel.dao.service.logedInUserApiResponse;
import com.sipl.mspvl.dao.repositories.UserRespository;
import com.sipl.mspvl.exception.SelfBlockException;
import com.sipl.mspvl.response.CurrentLoginUserApiResponse;
import com.sipl.mspvl.response.LoggedInUsers;
import com.sipl.mspvl.utilites.RedisUserDetailsCacheService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CurrentLoginUserService {

	@Value("${project.name}")
	public String projectName;

	@Value("${session-validity}")
	private long sessionValidity;

	@Autowired
	private RedisUserDetailsCacheService redisUserDetailsCacheService;
	@Autowired
	private UserRespository userRespository;
	
	public CurrentLoginUserApiResponse getAllCurrentLoginUser() {
		try {
			log.info("Calling Get all Current login user");
			List<String> loggedInUsers = redisUserDetailsCacheService.getLoggedInUsers();
			fetchLoggedInUserDetails(loggedInUsers);
			CurrentLoginUserApiResponse response = new CurrentLoginUserApiResponse();
			// .loggedInUsers..setLoggedInUsers(loggedInUsers);
			return new CurrentLoginUserApiResponse(loggedInUsers, HttpStatus.OK, "Get all current login users", false);
		} catch (final Exception e) {
			log.error("Exception while Calling Current login user: ", e);
		}
		log.info("Returning error response due to exception");
		return new CurrentLoginUserApiResponse(null, HttpStatus.INTERNAL_SERVER_ERROR,
				"Error while Geting current login users", true);
	}

	private List<LoggedInUsers> fetchLoggedInUserDetails(List<String> loggedInUsers) {
		// TODO Auto-generated method stub
		return loggedInUsers.stream().map(userRespository::findUserBfindUserByUsernameyUsername);
	}

	public CurrentLoginUserApiResponse deleteFromCache(String userId) {

		UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		String requesterUserId = projectName + userDetails.getUsername();
		String userCacheKey = projectName + userId;
		try {
			redisUserDetailsCacheService.blockUser(requesterUserId, userCacheKey);

			return new CurrentLoginUserApiResponse(null, HttpStatus.OK,
					"User " + userId + " has been blocked and logged out", true);
		} catch (SelfBlockException e) {
			return new CurrentLoginUserApiResponse(null, HttpStatus.FORBIDDEN, e.getMessage(), false);
		}
	}
}
