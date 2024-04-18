package com.sipl.mspvl.dao.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.entities.LoginActivity;
import com.sipl.mspvl.dao.entities.Role;
import com.sipl.mspvl.dao.entities.User;
import com.sipl.mspvl.dao.repositories.RoleRepository;
import com.sipl.mspvl.dao.repositories.UserRespository;
import com.sipl.mspvl.dtos.UserDto;
import com.sipl.mspvl.mappers.UserMapper;
import com.sipl.mspvl.response.UserApiResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
//@CacheConfig(cacheNames = "user")
public class UserService {
	@Autowired
	private UserRespository userRespository;

	@Autowired
	private UserMapper userMapper;

	@Autowired
	private RoleRepository roleRepository;

	@Value("${maxWrongPasswordAttempts}")
	private Integer maxWrongPasswordAttempts;

	@Value("${lockoutDurationMinutes}")
	private Integer lockoutDurationMinutes;

	public ResponseEntity<UserApiResponse> validateUser(String userId, String password, HttpServletRequest request) {
		log.info("User validate endpoint, userID: " + userId);
		Optional<User> optionalUserByUserId = userRespository.findForValidateUserId(userId);

		if (optionalUserByUserId.isPresent()) {
			User userByUserId = optionalUserByUserId.get();

			if (userByUserId.isBlocked()) {
				LocalDateTime unblockTime = userByUserId.getUnblockTime();
				if (unblockTime != null && LocalDateTime.now().isBefore(unblockTime)) {
					log.info("user is blocked " + userByUserId);
					return new ResponseEntity<>(new UserApiResponse(null, null, HttpStatus.UNAUTHORIZED,
							"Account blocked. Please try again later.", true), HttpStatus.OK);
				} else {
					userByUserId.setBlocked(false);
					userByUserId.setBlockTime(null);
					userByUserId.setUnblockTime(null);
				}
			}

			if (password.equals(userByUserId.getPassword())) {
				userByUserId.setWrongPasswordAttempts(0);
				userByUserId.setLastLoginTime(LocalDateTime.now());
				LoginActivity loginActivity = new LoginActivity(LocalDateTime.now(), request.getRemoteAddr(),
						request.getHeader("User-Agent"));
				log.info("login Activity " + loginActivity);
				userRespository.saveLoginActivity(LocalDateTime.now(), request.getRemoteAddr(),
						request.getHeader("User-Agent"), userByUserId.getId());

				ResponseEntity<UserApiResponse> userApiResponseResponseEntity = new ResponseEntity<>(
						new UserApiResponse(userMapper.mapUserToUserDto(userByUserId), null, HttpStatus.OK,
								"User validated", false),
						HttpStatus.OK);
				log.info("User validate, sending response back: " + userApiResponseResponseEntity);
				return userApiResponseResponseEntity;
			} else {
				userByUserId.setWrongPasswordAttempts(
						(userByUserId.getWrongPasswordAttempts() == null ? 0 : userByUserId.getWrongPasswordAttempts())
								+ 1);
				userRespository.save(userByUserId);
				if (userByUserId.getWrongPasswordAttempts() >= maxWrongPasswordAttempts) {
					userByUserId.setBlocked(true);
					userByUserId.setBlockTime(LocalDateTime.now());
					userByUserId.setUnblockTime(LocalDateTime.now().plusMinutes(lockoutDurationMinutes));
					userByUserId.setWrongPasswordAttempts(0);
					userRespository.save(userByUserId);

					return new ResponseEntity<>(new UserApiResponse(null, null, HttpStatus.UNAUTHORIZED,
							"Invalid Username or Password", true), HttpStatus.OK);
				} else {
					int remainingAttempts = maxWrongPasswordAttempts - userByUserId.getWrongPasswordAttempts();
					String message = String.format("Invalid Username or Password. You have %d attempts remaining.",
							remainingAttempts);
					return new ResponseEntity<>(new UserApiResponse(null, null, HttpStatus.UNAUTHORIZED, message, true),
							HttpStatus.OK);
				}
			}
		} else {
			int remainingAttempts = maxWrongPasswordAttempts;
			String message = String.format("Invalid Username or Password. You have %d attempts remaining.",
					remainingAttempts);
			return new ResponseEntity<>(new UserApiResponse(null, null, HttpStatus.UNAUTHORIZED, message, true),
					HttpStatus.OK);
		}
	}

//		@Cacheable
	public UserApiResponse getById(Integer id) {
		log.info("In User getById method ID: " + id);
		try {
			final Optional<User> userFetchedFromDb = userRespository.findById(id);
			log.debug("User getById response: " + userFetchedFromDb);
			if (userFetchedFromDb.isPresent()) {
				final UserDto userDto = userMapper.mapUserToUserDto(userFetchedFromDb.get());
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

	// @Cacheable

	public UserApiResponse getAll() {
		try {
			log.info("User getAll endpoint");
			final List<User> userFetchFromDb = (List<User>) userRespository.findAll();
			log.debug("User getAll response: " + userFetchFromDb);
			if (null != userFetchFromDb) {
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

//		@CacheEvict(allEntries = true)

	public UserApiResponse add(UserDto userDto) {
		try {
			log.info("In User AddEndpointCalled : " + userDto);
			final User userIdFetchedFromDb = userRespository.findByUserId(userDto.getUserId());
			log.debug("User Add method response: " + userIdFetchedFromDb);
			if (userIdFetchedFromDb != null) {
				if (!userIdFetchedFromDb.getActive()) {
					userIdFetchedFromDb.setActive(true);
					userIdFetchedFromDb.setBlocked(false);
					final User activatedUser = userRespository.save(userIdFetchedFromDb);
					log.info("Activated User : " + activatedUser);
					return new UserApiResponse(userMapper.mapUserToUserDto(activatedUser), null, HttpStatus.CREATED,
							"User added successfully", false);
				} else
					log.error("UserId already exists : " + userDto);
				return new UserApiResponse(null, null, HttpStatus.ALREADY_REPORTED, "UserId already exists", true);
			} else {

				String encryptedPassword = encryptedPassword(userDto.getPassword());
				User userSavedTodb = userMapper.mapUserDtoToUser(userDto);
				userSavedTodb.setActive(true);
				userSavedTodb.setBlocked(false);
				userSavedTodb.setCreationTime(LocalDateTime.now());

				userSavedTodb.setPassword(encryptedPassword);
				log.info("userSavedTodb " + userSavedTodb);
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

	private String encryptedPassword(String password) {
		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
		return encoder.encode(password);
	}

	// @CacheEvict(allEntries = true)

	public UserApiResponse update(UserDto userDto) {
		try {
			final List<User> userFromDb = userRespository.findByUser(userDto.getUserId());
			if (!userFromDb.isEmpty()) {
				User userToBeUpdated = userFromDb.get(0);

				if (userDto.getPassword() != null && !userDto.getPassword().isEmpty()) {
					String encryptedPassword = encryptedPassword(userDto.getPassword());
					userToBeUpdated.setPassword(encryptedPassword);
				}

//				userToBeUpdated.setPassword(userDto.getPassword());
				userToBeUpdated.setName(userDto.getName());
				Optional<Role> role = roleRepository.findById(Integer.parseInt(userDto.getRoleId()));
				if (role.isPresent()) {
					userToBeUpdated.setRole(role.get());
				}
				User updatedUser = userRespository.save(userToBeUpdated);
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

}