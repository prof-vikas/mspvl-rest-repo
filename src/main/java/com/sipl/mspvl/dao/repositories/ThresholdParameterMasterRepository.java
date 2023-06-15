package com.sipl.mspvl.dao.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.sipl.mspvl.dao.entities.ThresholdParameterMasters;

public interface ThresholdParameterMasterRepository extends CrudRepository<ThresholdParameterMasters, Integer> {
	@Query("from ThresholdParameterMasters TP INNER JOIN WattageTechnologyMaster WM on  WM.wattageId=TP.wattageTechnologyMaster.wattageId where WM.wattage= ?1 and WM.technology = ?2 and TP.isActive= 1")
	List<ThresholdParameterMasters> getActiveThresholdParameterValue(Integer wattage, String technology);

	// @Query("from ThresholdParameterMasters TP where TP.keyElement=?1 and
	// TP.isActive= 1")
	// List<ThresholdParameterMasters> findActiveThresholdValueBasedOnKey(String
	// keyElement);

	@Query("from ThresholdParameterMasters TP where TP.wattageTechnologyMaster.wattageId=?1 and TP.keyElement=?2 and TP.isActive= 1")
	List<ThresholdParameterMasters> findActiveThresholdValueBasedOnKey(Integer wattageId, String keyElement);
}
