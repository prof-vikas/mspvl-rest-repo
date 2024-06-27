package com.sipl.mspvl.dao.repositories;

import java.util.List;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.sipl.mspvl.dao.entities.GlobalThresholdParameterMaster;

public interface GlobalThresholdParameterRepository extends CrudRepository<GlobalThresholdParameterMaster, Integer> {
	
	@Query("select t from GlobalThresholdParameterMaster t where t.isActive=1 and t.key=?1")
	GlobalThresholdParameterMaster findActiveGlobalThresholdValueBasedOnKey(String key);
	
	@Cacheable(value = "GlobalThresholdParameterMSPVL")
	@Query("select t from GlobalThresholdParameterMaster t where t.isActive=1")
	List<GlobalThresholdParameterMaster> findAllActiveGlobalThresholdValue();
	
}
