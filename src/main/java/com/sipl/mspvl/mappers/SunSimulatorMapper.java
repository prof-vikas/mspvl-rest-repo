package com.sipl.mspvl.mappers;

import java.util.List;

import org.mapstruct.Mapper;

import com.sipl.mspvl.dao.entities.SunSimulator;
import com.sipl.mspvl.dtos.SunSimulatorDto;

@Mapper(componentModel = "spring")
public interface SunSimulatorMapper {
    SunSimulator mapSunSimulatorDtosToSunSimulator(SunSimulatorDto sunSimulatorDtoToBeAdded);

    List<SunSimulatorDto> mapSunSimulatorsToSunSimulatorDtos(List<SunSimulator> sunSimulators);

    SunSimulatorDto mapSunSimulatorToSunSimulatorDto(SunSimulator sunSimulator);
}
