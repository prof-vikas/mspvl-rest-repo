package com.sipl.mspvl.dao.repositories;

import java.util.List;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.repository.CrudRepository;

import com.sipl.mspvl.dao.entities.ModuleLine;





public interface ModuleLineRepository  extends CrudRepository<ModuleLine, Integer> {

	@Cacheable("getAllModuleLineCache")
	List<ModuleLine> findAll();

}
