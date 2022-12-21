package com.sipl.mspvl.dao.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.sipl.mspvl.dao.entities.RfidModuleStatus;

@Repository
public interface RfidModuleStatusRepository extends CrudRepository<RfidModuleStatus, Integer>{
	@Query("select t from RfidModuleStatus t")
	RfidModuleStatus getRfidStatusDetails();

	@Query("select t from RfidModuleStatus t where t.id=?1")
	Optional<RfidModuleStatus> getRfidStatusBasedOnId(Integer id);
}
