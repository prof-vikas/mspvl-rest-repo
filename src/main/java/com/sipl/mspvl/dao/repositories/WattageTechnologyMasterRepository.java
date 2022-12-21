package com.sipl.mspvl.dao.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.sipl.mspvl.dao.entities.WattageTechnologyMaster;

public interface WattageTechnologyMasterRepository extends CrudRepository<WattageTechnologyMaster, Integer> {
    @Query("select w from WattageTechnologyMaster w where w.wattage=?1 and w.technology=?2")
    WattageTechnologyMaster findWattageDetailsBasedOnWattageAndTechnology(Integer wattage, String technology);

    @Query("select DISTINCT(wattage) from WattageTechnologyMaster ")
    List<Integer> getUniqueWattages();

    @Query("select DISTINCT(technology) from WattageTechnologyMaster ")
    List<String> getUniqueTechnology();
}
