package com.sipl.mspvl.dao.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.entities.Role;
import com.sipl.mspvl.dao.entities.User;
import com.sipl.mspvl.dao.entities.UserInterface;
import com.sipl.mspvl.dao.repositories.RoleRepository;
import com.sipl.mspvl.dao.repositories.UserInterfaceRepository;
import com.sipl.mspvl.dao.repositories.UserRespository;
import com.sipl.mspvl.dtos.UserDto;
import com.sipl.mspvl.mappers.UserMapper;
import com.sipl.mspvl.response.UserApiResponse;
import com.sipl.mspvl.utilites.CustomPasswordEncoder;
import com.sipl.mspvl.utilites.EncryptionDecryptionUtil;
import com.sipl.mspvl.utilites.RedisUserDetailsCacheService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@CacheConfig(cacheNames = "user")
public class UserService {
	@Autowired
	private UserRespository userRespository;

	@Autowired
	private UserMapper userMapper;

	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	EncryptionDecryptionUtil encryptionUtil;

	@Autowired
	CustomPasswordEncoder customPasswordEncoder;

//	@Autowired
//	private CacheServiceConfig cacheServiceConfig;

	@Autowired
	private RedisUserDetailsCacheService redisUserDetailsCacheService;

	@Value("${project.name}")
	public String projectName;

	@Autowired
	private UserInterfaceRepository userInterfaceRepository;
	// @Cacheable
	public ResponseEntity<UserApiResponse> validateUser(String userId, String password) {
		log.info("User validate endpoint, userID: " + userId + ", password: " + password);
		final Optional<User> optionalUserByUserId = userRespository.findByUserActiveId(userId);
		log.info("User validate endpoint response from DB: " + optionalUserByUserId);
		if (optionalUserByUserId.isPresent()) {
			final User userByUserId = optionalUserByUserId.get();
//	    if (userByUserId.getPassword().equals(password)) {
			// if (bCryptPasswordEncoder.matches(password, userByUserId.getPassword())) {
			if (customPasswordEncoder.matches(encryptionUtil.decryptMsg(password), userByUserId.getPassword())) {
				final ResponseEntity<UserApiResponse> userApiResponseResponseEntity = new ResponseEntity<>(
						new UserApiResponse(userMapper.mapUserToUserDto(userByUserId), null, HttpStatus.OK,
								"User validated", false),
						HttpStatus.OK);
				log.info("User validate, sending response back: " + userApiResponseResponseEntity);
				return userApiResponseResponseEntity;
			} else {
				return new ResponseEntity<>(
						new UserApiResponse(null, null, HttpStatus.UNAUTHORIZED, "Invalid Username or Password", true),
						HttpStatus.OK);
			}
		}
		log.info("User validate endpoint response: Invalid User details");
		return new ResponseEntity<>(
				new UserApiResponse(null, null, HttpStatus.UNAUTHORIZED, "UserId Doesn't Exists", true), HttpStatus.OK);
	}

	@Cacheable(value = "MSPVLUSER")
	public UserApiResponse getById(Integer id) {
		log.info("In User getById method ID: " + id);
		try {
			final Optional<User> userFetchedFromDb = userRespository.findById(id);
			log.debug("User getById response: " + userFetchedFromDb);
			if (userFetchedFromDb.isPresent()) {
				final UserDto userDto = userMapper.mapUserToUserDto(userFetchedFromDb.get());
				userDto.setPassword(encryptionUtil.decryptMsg(userDto.getPassword()));
				log.info("Sending userFetchedFromDb response: " + userDto);
				return new UserApiResponse(userDto, null, HttpStatus.OK, "UserId fetched" + id, false);
			} else {
				return new UserApiResponse(null, null, HttpStatus.NOT_FOUND, "UserId doesn't exists", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("User getAll JDBCConnectionException:", e);
		} catch (final Exception e) {
			log.error("User getAll Exception: ", e);
		}
		return new UserApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	@Cacheable(value = "MSPVLUSER")
	public UserApiResponse getAll() {
		try {
			log.info("User getAll endpoint");
			final List<User> userFetchFromDb = (List<User>) userRespository.findAll();
			log.debug("User getAll response: " + userFetchFromDb);
			if (!userFetchFromDb.isEmpty()) {
				for (User userDetais : userFetchFromDb) {
					userDetais.setPassword(encryptionUtil.decryptMsg(userDetais.getPassword()));
				}
				final UserApiResponse userApiResponse = new UserApiResponse(null,
						userMapper.mapUsersToUserDtos(userFetchFromDb), HttpStatus.OK, "User list found", false);
				log.info("Sending getAll response: " + userApiResponse);
				return userApiResponse;
			}
			log.info("User getAll: no records found");
			return new UserApiResponse(null, null, HttpStatus.NOT_FOUND, "User list Not found", true);
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("User getAll JDBCConnectionException: ", e);
		} catch (final Exception e) {
			log.error("User getAll Exception: ", e);
		}
		return new UserApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	@CacheEvict(value = "MSPVLUSER",allEntries = true)
	public UserApiResponse add(UserDto userDto) {
		try {
			log.info("In User AddEndpointCalled : " + userDto);
			final User userIdFetchedFromDb = userRespository.findByUserId(userDto.getUserId());
			log.debug("User Add method response: " + userIdFetchedFromDb);
			if (userIdFetchedFromDb != null) {
				if (!userIdFetchedFromDb.getActive()) {
					userIdFetchedFromDb.setActive(true);
					userIdFetchedFromDb.setPassword(customPasswordEncoder.encode(userDto.getPassword()));
					userIdFetchedFromDb.setIsBlocked(false);
					userIdFetchedFromDb.setWrongPasswordAttempts(0);
					userIdFetchedFromDb.setFailedLoginAttempts(0);
					final User activatedUser = userRespository.save(userIdFetchedFromDb);
					log.info("Activated User : " + activatedUser);
					return new UserApiResponse(userMapper.mapUserToUserDto(activatedUser), null, HttpStatus.CREATED,
							"User added successfully", false);
				} else
					log.error("UserId already exists : " + userDto);
				return new UserApiResponse(null, null, HttpStatus.ALREADY_REPORTED, "UserId already exists", true);
			} else {

				User userSavedTodb = userMapper.mapUserDtoToUser(userDto);
				userSavedTodb.setActive(true);
				userSavedTodb.setCreationTime(LocalDateTime.now());
				userSavedTodb.setPassword(customPasswordEncoder.encode(userDto.getPassword()));
				userSavedTodb.setIsBlocked(false);
				userSavedTodb.setWrongPasswordAttempts(0);
				User userTobeSend = userRespository.save(userSavedTodb);
				log.info("User Saved to Db :" + userTobeSend);
				return new UserApiResponse(userMapper.mapUserToUserDto(userTobeSend), null, HttpStatus.CREATED,
						"User added successfully", false);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("Database connectivity error,Name: " + userDto.getName() + ", Error: ", e);
		}
		return new UserApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	@CacheEvict(value = "MSPVLUSER", allEntries = true)
	public UserApiResponse update(UserDto userDto) {
		try {
			final List<User> userFromDb = userRespository.findByUser(userDto.getUserId());
			if (!userFromDb.isEmpty()) {
				User userToBeUpdated = userFromDb.get(0);
				// userToBeUpdated.setPassword(userDto.getPassword());
//				userToBeUpdated.setPassword(bCryptPasswordEncoder.encode(userToBeUpdated.getPassword()));
				userToBeUpdated.setPassword(customPasswordEncoder.encode(userDto.getPassword()));
				userToBeUpdated.setName(userDto.getName());
				Optional<Role> role = roleRepository.findById(Integer.parseInt(userDto.getRoleId()));
				if (role.isPresent()) {
					userToBeUpdated.setRole(role.get());
				}
				User updatedUser = userRespository.save(userToBeUpdated);
				updatedUser.setPassword(null);
				return new UserApiResponse(userMapper.mapUserToUserDto(updatedUser), null, HttpStatus.CREATED,
						"updated successfully", false);
			} else {
				log.error("UserId Does Not Exists : " + userDto);
				return new UserApiResponse(null, null, HttpStatus.ALREADY_REPORTED, "UserId Does Not Exists", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("Database connectivity error,Name: " + userDto.getName() + ", Error: " + e);
			return new UserApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
		}
	}

	 @CacheEvict(value = "MSPVLUSER",allEntries = true)
	public UserApiResponse deleteById(Integer userId) {
		log.info("In User deleteById method ID: " + userId);
		try {
			final Optional<User> userIdFetchedFromDb = userRespository.findById(userId);
			log.debug("User deleteById response: " + userIdFetchedFromDb);
			if (userIdFetchedFromDb.isPresent()) {
				User userFromDb = userIdFetchedFromDb.get();
				userFromDb.setActive(false);
				userRespository.save(userFromDb);
				log.info("Updated User with id: " + userId + ", active set to false");
				final UserDto userDtoToSend = userMapper.mapUserToUserDto(userFromDb);
				userDtoToSend.setPassword(null);
				log.info("Sending updated userIdFetchedFromDb response: " + userDtoToSend);

				return new UserApiResponse(userDtoToSend, null, HttpStatus.OK, "UserId deleted successfully" + userId,
						false);
			} else {
				return new UserApiResponse(null, null, HttpStatus.NOT_FOUND, "UserId doesn't exists", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("User getAll JDBCConnectionException:", e);
		} catch (final Exception e) {
			log.error("User getAll Exception: ", e);
		}
		return new UserApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	public UserApiResponse deleteFromCache(String userId) {
		try {
			log.info("Session key to delete is: {}", projectName + userId);
			redisUserDetailsCacheService.remove(projectName + userId);
			String pattern = projectName + userId + "_";
			log.info("Captcha session key to delete is: {}", pattern);
			redisUserDetailsCacheService.removeCaptcha(pattern);
			Pageable pageable = PageRequest.of(0, 1);
            List<UserInterface> userInterfaces = userInterfaceRepository.findLatestByUserName(userId, pageable);

            if (!userInterfaces.isEmpty()) {
                UserInterface userInterface = userInterfaces.get(0);
                userInterface.setLogoutTime(LocalDateTime.now());
                userInterfaceRepository.save(userInterface);
                return new UserApiResponse(null, null, HttpStatus.OK, "Session has been cleared for user " + userId, false);
            } 
			return new UserApiResponse(null, null, HttpStatus.OK, "Session has been cleared for user " + userId, false);
		} catch (final Exception e) {
			log.error("User deleteFromCache Exception: ", e);
			return new UserApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR,
					"Session has not been cleared for user " + userId, true);
		}
	}
}
