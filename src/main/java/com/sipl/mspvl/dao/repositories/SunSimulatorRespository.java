package com.sipl.mspvl.dao.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.sipl.mspvl.dao.entities.SunSimulator;

public interface SunSimulatorRespository extends CrudRepository<SunSimulator, Integer> {
    @Query("select ss from SunSimulator ss where ss.moduleLine.id=?1 and ss.moduleLine.name=?2")
    Iterable<SunSimulator> getSunSimulatorsByModuleLineId(int ModuleLineId, String moduleLineName);

    @Query("select ss from SunSimulator ss where ss.id=?1")
    SunSimulator getSunSimulatorBasedDetails(int id);

    @Query("select ss from SunSimulator ss where ss.id=?1")
	List<SunSimulator> getSunSimulatorsByModuleLineId(int lineId);

//	void getsunsimulatorline(int sunSimulatorId);
}
