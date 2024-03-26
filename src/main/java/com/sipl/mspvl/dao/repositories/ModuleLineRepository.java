package com.sipl.mspvl.dao.repositories;

import java.util.List;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.repository.CrudRepository;





public interface ModuleLineRepository  extends CrudRepository<ModuleLineMaster, Integer> {

	@Cacheable("getAllModuleLineCache")
	List<ModuleLineMaster> findAll();

}
