package com.sipl.mspvl.dao.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.entities.User;
import com.sipl.mspvl.dao.repositories.UserRespository;
import com.sipl.mspvl.dtos.LoggedInUsers;
import com.sipl.mspvl.exception.SelfBlockException;
import com.sipl.mspvl.response.CurrentLoginUserApiResponse;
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
	private UserRespository userRespository;

	@Autowired
	private RedisUserDetailsCacheService redisUserDetailsCacheService;

	public CurrentLoginUserApiResponse getAllCurrentLoginUser() {
		try {
			log.info("Calling Get all Current login user");
			List<String> loggedInUsers = redisUserDetailsCacheService.getLoggedInUsers();
			List<User> users = fetchLoggedInUserDetails(loggedInUsers);
			return new CurrentLoginUserApiResponse(mapToLoggedInUsers(users), HttpStatus.OK, "Get all current login users", false);
		} catch (final Exception e) {
			log.error("Exception while Calling Current login user: ", e);
		}
		log.info("Returning error response due to exception");
		return new CurrentLoginUserApiResponse(null, HttpStatus.INTERNAL_SERVER_ERROR,
				"Error while Geting current login users", true);
	}

	private List<LoggedInUsers> mapToLoggedInUsers(List<User> users) {
		List<LoggedInUsers> loggedInUsers = new ArrayList<LoggedInUsers>();
		for (User user : users) {
			LoggedInUsers loggedInUser = new LoggedInUsers();
			loggedInUser.setUserId(user.getUserId());
			loggedInUser.setUserName(user.getName());
			loggedInUsers.add(loggedInUser);
		}
		return loggedInUsers;
	}

	public List<User> fetchLoggedInUserDetails(List<String> loggedInUsers) {
		return loggedInUsers.stream().map(userRespository::findByUserActiveId).filter(Optional::isPresent)
				.map(Optional::get).collect(Collectors.toList());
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
