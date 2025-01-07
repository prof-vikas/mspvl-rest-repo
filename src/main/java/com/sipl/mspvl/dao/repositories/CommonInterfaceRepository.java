package com.sipl.mspvl.dao.repositories;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sipl.mspvl.dao.entities.CommonInterface;


@Repository
public interface CommonInterfaceRepository extends CrudRepository<CommonInterface, Integer> {

	@Query("SELECT s FROM CommonInterface s WHERE " + "(:barcode IS NULL OR s.barcode = :barcode) AND "
			+ "(:startDate IS NULL OR s.requestTimestamp >= :startDate) AND "
			+ "(:endDate IS NULL OR s.requestTimestamp <= :endDate) AND "
			+ "(:requestTypeId IS NULL OR s.requestType.requestTypeId = :requestTypeId) "
			+ "ORDER BY s.id DESC")
	Page<CommonInterface> searchSAPInterfaces(@Param("barcode") String barcode,
			@Param("startDate") LocalDateTime startDateTime, @Param("endDate") LocalDateTime endDateTime,
			@Param("requestTypeId") Integer requestTypeId, Pageable pageable);

}
