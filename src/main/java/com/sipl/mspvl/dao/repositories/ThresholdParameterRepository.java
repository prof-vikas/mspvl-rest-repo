package com.sipl.mspvl.dao.repositories;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.sipl.mspvl.dao.entities.ThresholdParameter;

public interface ThresholdParameterRepository extends CrudRepository<ThresholdParameter, Integer> {
    @Query("select t  from ThresholdParameter t where t.isActive=1")
    ThresholdParameter findActiveThresholdValue();
}
