package com.sipl.mspvl.mappers;

import com.sipl.mspvl.dao.entities.SunSimulator;
import com.sipl.mspvl.dtos.SunSimulatorDto;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2024-07-08T17:06:30+0530",
    comments = "version: 1.3.0.Beta2, compiler: javac, environment: Java 1.8.0_144 (Oracle Corporation)"
)
@Component
public class SunSimulatorMapperImpl implements SunSimulatorMapper {

    @Override
    public SunSimulator mapSunSimulatorDtosToSunSimulator(SunSimulatorDto sunSimulatorDtoToBeAdded) {
        if ( sunSimulatorDtoToBeAdded == null ) {
            return null;
        }

        SunSimulator sunSimulator = new SunSimulator();

        sunSimulator.setId( sunSimulatorDtoToBeAdded.getId() );
        sunSimulator.setName( sunSimulatorDtoToBeAdded.getName() );
        sunSimulator.setServerName( sunSimulatorDtoToBeAdded.getServerName() );
        sunSimulator.setSunSimulatorOnline( sunSimulatorDtoToBeAdded.isSunSimulatorOnline() );

        return sunSimulator;
    }

    @Override
    public List<SunSimulatorDto> mapSunSimulatorsToSunSimulatorDtos(List<SunSimulator> sunSimulators) {
        if ( sunSimulators == null ) {
            return null;
        }

        List<SunSimulatorDto> list = new ArrayList<SunSimulatorDto>( sunSimulators.size() );
        for ( SunSimulator sunSimulator : sunSimulators ) {
            list.add( mapSunSimulatorToSunSimulatorDto( sunSimulator ) );
        }

        return list;
    }

    @Override
    public SunSimulatorDto mapSunSimulatorToSunSimulatorDto(SunSimulator sunSimulator) {
        if ( sunSimulator == null ) {
            return null;
        }

        SunSimulatorDto sunSimulatorDto = new SunSimulatorDto();

        sunSimulatorDto.setId( sunSimulator.getId() );
        sunSimulatorDto.setName( sunSimulator.getName() );
        sunSimulatorDto.setServerName( sunSimulator.getServerName() );
        sunSimulatorDto.setSunSimulatorOnline( sunSimulator.isSunSimulatorOnline() );

        return sunSimulatorDto;
    }
}
