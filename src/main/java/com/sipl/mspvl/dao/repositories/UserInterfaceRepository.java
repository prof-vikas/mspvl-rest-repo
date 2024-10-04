package com.sipl.mspvl.dao.repositories;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.sipl.mspvl.dao.entities.UserInterface;

public interface UserInterfaceRepository extends CrudRepository<UserInterface, Integer> {

	
	  @Query("SELECT u FROM UserInterface u WHERE u.user.name = ?1 ORDER BY u.loginTime DESC")
	  List<UserInterface> findLatestByUserName(String userId, Pageable pageable);

}
