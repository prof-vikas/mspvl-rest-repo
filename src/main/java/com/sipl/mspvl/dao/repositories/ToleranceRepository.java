package com.sipl.mspvl.dao.repositories;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.sipl.mspvl.dao.entities.Tolerance;

public interface ToleranceRepository extends CrudRepository<Tolerance, Integer> {
    @Query("select t from Tolerance t where t.isActive=1")
    Tolerance findActiveTolerance();

    @Query("select t  from Tolerance t")
    Tolerance findToleranceValue();
}
