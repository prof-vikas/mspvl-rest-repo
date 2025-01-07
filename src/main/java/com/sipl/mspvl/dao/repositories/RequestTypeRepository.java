package com.sipl.mspvl.dao.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.sipl.mspvl.dao.entities.RequestType;

@Repository
public interface RequestTypeRepository extends JpaRepository<RequestType, Long> {

	@Query("select r from RequestType r where r.requestTypeId=?1")
	Optional<RequestType> findByRequestTypeId(Integer requestTypeId);
}