package com.sipl.mspvl.dao.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.sipl.mspvl.dao.entities.User;

public interface UserRespository extends CrudRepository<User, Integer> {
	@Query("select u from User u where u.userId=?1 and u.active =true")
	Optional<User> findByUserActiveId(String userId);

	@Query(nativeQuery = true, value = "select * from dbo.user_master where employee_id=?1 and active = 'true' ")
	List<User> findByUser(String userId);

	@Query(nativeQuery = true, value = "select * from dbo.user_master where active = 'true'")
	List<User> findAll();

	@Query("select u from User u where u.id=?1 and u.active =true")
	Optional<User> findById(Integer id);

//
	@Query("select u from User u where u.userId=?1 and u.isBlocked=false")
	User findByUserId(String userId);

	@Query("select u from User u where u.userId=?1")
	User findByUserId(Integer Id);

	@Query("select u from User u where u.userId=?1")
	Optional<User> findForValidateUserId(String userId);

	@Query("SELECT u FROM User u WHERE u.name = ?1")
	Optional<User> findByUsername(String username);

	@Modifying
	@Transactional
	@Query(value = "INSERT INTO login_activity (loginTime, ipAddress, userAgent, user_id) "
			+ "VALUES (?1, ?2, ?3, ?4)", nativeQuery = true)
	void saveLoginActivity(LocalDateTime now, String remoteAddr, String header, Integer id);

}
