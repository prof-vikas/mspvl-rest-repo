package com.sipl.mspvl.dao.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.sipl.mspvl.dao.entities.SAPStatus;

@Repository
public interface SapStatusRepository extends CrudRepository<SAPStatus, Integer> {
	@Query("select t from SAPStatus t")
	SAPStatus getSapStatusDetails();

	@Query("select t from SAPStatus t where t.id=?1")
	Optional<SAPStatus> getSapStatusBasedOnId(Integer id);
}
