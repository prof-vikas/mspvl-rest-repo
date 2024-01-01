package com.sipl.mspvl.mappers;

import com.sipl.mspvl.dao.entities.GlobalThresholdParameterMaster;
import com.sipl.mspvl.dtos.GlobalThresholdParameterMasterDto;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2024-01-01T14:47:11+0530",
    comments = "version: 1.3.0.Beta2, compiler: javac, environment: Java 1.8.0_144 (Oracle Corporation)"
)
@Component
public class GlobalThresholdParameterMapperImpl implements GlobalThresholdParameterMapper {

    @Override
    public GlobalThresholdParameterMasterDto mapGlobalThresholdParameterMasterToGlobalThresholdParameterDto(GlobalThresholdParameterMaster globalThresholdParameterMaster) {
        if ( globalThresholdParameterMaster == null ) {
            return null;
        }

        GlobalThresholdParameterMasterDto globalThresholdParameterMasterDto = new GlobalThresholdParameterMasterDto();

        globalThresholdParameterMasterDto.setId( globalThresholdParameterMaster.getId() );
        globalThresholdParameterMasterDto.setKey( globalThresholdParameterMaster.getKey() );
        globalThresholdParameterMasterDto.setValue( globalThresholdParameterMaster.getValue() );
        globalThresholdParameterMasterDto.setTolerance( globalThresholdParameterMaster.getTolerance() );
        globalThresholdParameterMasterDto.setToleranceUnit( globalThresholdParameterMaster.getToleranceUnit() );
        globalThresholdParameterMasterDto.setIsEnabled( globalThresholdParameterMaster.getIsEnabled() );
        globalThresholdParameterMasterDto.setCreatedBy( globalThresholdParameterMaster.getCreatedBy() );
        globalThresholdParameterMasterDto.setCreatedTime( globalThresholdParameterMaster.getCreatedTime() );
        globalThresholdParameterMasterDto.setModifiedBy( globalThresholdParameterMaster.getModifiedBy() );
        globalThresholdParameterMasterDto.setModifiedTime( globalThresholdParameterMaster.getModifiedTime() );
        globalThresholdParameterMasterDto.setIsActive( globalThresholdParameterMaster.getIsActive() );

        return globalThresholdParameterMasterDto;
    }

    @Override
    public GlobalThresholdParameterMaster mapGlobalThresholdParameterDtoToGlobalThresholdParameterMaster(GlobalThresholdParameterMasterDto globalThresholdParameterMasterDto) {
        if ( globalThresholdParameterMasterDto == null ) {
            return null;
        }

        GlobalThresholdParameterMaster globalThresholdParameterMaster = new GlobalThresholdParameterMaster();

        globalThresholdParameterMaster.setId( globalThresholdParameterMasterDto.getId() );
        globalThresholdParameterMaster.setKey( globalThresholdParameterMasterDto.getKey() );
        globalThresholdParameterMaster.setValue( globalThresholdParameterMasterDto.getValue() );
        globalThresholdParameterMaster.setTolerance( globalThresholdParameterMasterDto.getTolerance() );
        globalThresholdParameterMaster.setToleranceUnit( globalThresholdParameterMasterDto.getToleranceUnit() );
        globalThresholdParameterMaster.setIsEnabled( globalThresholdParameterMasterDto.getIsEnabled() );
        globalThresholdParameterMaster.setCreatedBy( globalThresholdParameterMasterDto.getCreatedBy() );
        globalThresholdParameterMaster.setCreatedTime( globalThresholdParameterMasterDto.getCreatedTime() );
        globalThresholdParameterMaster.setModifiedBy( globalThresholdParameterMasterDto.getModifiedBy() );
        globalThresholdParameterMaster.setModifiedTime( globalThresholdParameterMasterDto.getModifiedTime() );
        globalThresholdParameterMaster.setIsActive( globalThresholdParameterMasterDto.getIsActive() );

        return globalThresholdParameterMaster;
    }

    @Override
    public List<GlobalThresholdParameterMasterDto> mapGlobalThresholdParameterMasterToGlobalThresholdParameterMasterDtos(List<GlobalThresholdParameterMaster> globalThresholdParameterMasters) {
        if ( globalThresholdParameterMasters == null ) {
            return null;
        }

        List<GlobalThresholdParameterMasterDto> list = new ArrayList<GlobalThresholdParameterMasterDto>( globalThresholdParameterMasters.size() );
        for ( GlobalThresholdParameterMaster globalThresholdParameterMaster : globalThresholdParameterMasters ) {
            list.add( mapGlobalThresholdParameterMasterToGlobalThresholdParameterDto( globalThresholdParameterMaster ) );
        }

        return list;
    }
}
