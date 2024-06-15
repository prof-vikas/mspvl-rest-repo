package com.sipl.mspvl.mappers;

import com.sipl.mspvl.dao.entities.WattageTechnologyMaster;
import com.sipl.mspvl.dtos.WattageTechnologyMasterDto;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2024-06-15T14:51:44+0530",
    comments = "version: 1.3.0.Beta2, compiler: javac, environment: Java 1.8.0_144 (Oracle Corporation)"
)
@Component
public class WattageTechnologyMasterMapperImpl implements WattageTechnologyMasterMapper {

    @Override
    public List<WattageTechnologyMasterDto> mapWattageTechnologyMasterToWattageTechnologyMasterdDto(List<WattageTechnologyMaster> wattageTechnologyMaster) {
        if ( wattageTechnologyMaster == null ) {
            return null;
        }

        List<WattageTechnologyMasterDto> list = new ArrayList<WattageTechnologyMasterDto>( wattageTechnologyMaster.size() );
        for ( WattageTechnologyMaster wattageTechnologyMaster1 : wattageTechnologyMaster ) {
            list.add( mapWattageTechnologyMasterToWattageTechnologyMasterDto( wattageTechnologyMaster1 ) );
        }

        return list;
    }

    @Override
    public WattageTechnologyMaster mapWattageTechnologyMasterdDtoToWattageTechnologyMaster(WattageTechnologyMasterDto wattageTechnologyMasterDto) {
        if ( wattageTechnologyMasterDto == null ) {
            return null;
        }

        WattageTechnologyMaster wattageTechnologyMaster = new WattageTechnologyMaster();

        wattageTechnologyMaster.setWattageId( wattageTechnologyMasterDto.getWattageId() );
        wattageTechnologyMaster.setWattage( wattageTechnologyMasterDto.getWattage() );
        wattageTechnologyMaster.setTechnology( wattageTechnologyMasterDto.getTechnology() );
        wattageTechnologyMaster.setCreatedBy( wattageTechnologyMasterDto.getCreatedBy() );
        wattageTechnologyMaster.setCreatedTime( wattageTechnologyMasterDto.getCreatedTime() );

        return wattageTechnologyMaster;
    }

    @Override
    public WattageTechnologyMasterDto mapWattageTechnologyMasterToWattageTechnologyMasterDto(WattageTechnologyMaster wattageTechnologyMaster) {
        if ( wattageTechnologyMaster == null ) {
            return null;
        }

        WattageTechnologyMasterDto wattageTechnologyMasterDto = new WattageTechnologyMasterDto();

        wattageTechnologyMasterDto.setWattageId( wattageTechnologyMaster.getWattageId() );
        wattageTechnologyMasterDto.setWattage( wattageTechnologyMaster.getWattage() );
        wattageTechnologyMasterDto.setTechnology( wattageTechnologyMaster.getTechnology() );
        wattageTechnologyMasterDto.setCreatedBy( wattageTechnologyMaster.getCreatedBy() );
        wattageTechnologyMasterDto.setCreatedTime( wattageTechnologyMaster.getCreatedTime() );

        return wattageTechnologyMasterDto;
    }
}
