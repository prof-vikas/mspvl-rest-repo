package com.sipl.mspvl.dao.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.sipl.mspvl.dao.entities.EmailMaster;


public interface EmailRepository extends CrudRepository<EmailMaster, Integer>{

    @Query("select e from EmailMaster e where e.emailId=?1 and e.active=1")
	EmailMaster findByEmailId(String emailId);

    @Query("select e from EmailMaster e where e.active=1")
	List<EmailMaster> findAllActiveEmails();
}
