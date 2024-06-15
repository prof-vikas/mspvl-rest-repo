package com.sipl.mspvl.mappers;

import com.sipl.mspvl.dao.entities.ThresholdParameterMasters;
import com.sipl.mspvl.dao.entities.WattageTechnologyMaster;
import com.sipl.mspvl.dtos.ThresholdMasterDto;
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
public class ThresholdMasterMapperImpl implements ThresholdMasterMapper {

    @Override
    public ThresholdMasterDto mapThresholdParameterMastersToThresholdMasterDto(ThresholdParameterMasters thresholdParameterFetchedFromDb) {
        if ( thresholdParameterFetchedFromDb == null ) {
            return null;
        }

        ThresholdMasterDto thresholdMasterDto = new ThresholdMasterDto();

        Integer wattage = thresholdParameterFetchedFromDbWattageTechnologyMasterWattage( thresholdParameterFetchedFromDb );
        if ( wattage != null ) {
            thresholdMasterDto.setWattage( wattage );
        }
        String technology = thresholdParameterFetchedFromDbWattageTechnologyMasterTechnology( thresholdParameterFetchedFromDb );
        if ( technology != null ) {
            thresholdMasterDto.setTechnology( technology );
        }
        Integer wattageId = thresholdParameterFetchedFromDbWattageTechnologyMasterWattageId( thresholdParameterFetchedFromDb );
        if ( wattageId != null ) {
            thresholdMasterDto.setWattageId( wattageId );
        }
        thresholdMasterDto.setId( thresholdParameterFetchedFromDb.getId() );
        thresholdMasterDto.setKeyElement( thresholdParameterFetchedFromDb.getKeyElement() );
        thresholdMasterDto.setValue( thresholdParameterFetchedFromDb.getValue() );
        thresholdMasterDto.setIsEnabled( thresholdParameterFetchedFromDb.getIsEnabled() );
        thresholdMasterDto.setIsDeleted( thresholdParameterFetchedFromDb.getIsDeleted() );
        thresholdMasterDto.setCreatedBy( thresholdParameterFetchedFromDb.getCreatedBy() );
        thresholdMasterDto.setCreatedTime( thresholdParameterFetchedFromDb.getCreatedTime() );
        thresholdMasterDto.setModifiedBy( thresholdParameterFetchedFromDb.getModifiedBy() );
        thresholdMasterDto.setModifiedTime( thresholdParameterFetchedFromDb.getModifiedTime() );
        thresholdMasterDto.setIsActive( thresholdParameterFetchedFromDb.getIsActive() );

        return thresholdMasterDto;
    }

    @Override
    public ThresholdParameterMasters mapThresholdMasterDtoToThresholdParameterMasters(ThresholdMasterDto thresholdParameterFetchedFromUI) {
        if ( thresholdParameterFetchedFromUI == null ) {
            return null;
        }

        ThresholdParameterMasters thresholdParameterMasters = new ThresholdParameterMasters();

        thresholdParameterMasters.setWattageTechnologyMaster( thresholdMasterDtoToWattageTechnologyMaster( thresholdParameterFetchedFromUI ) );
        thresholdParameterMasters.setId( thresholdParameterFetchedFromUI.getId() );
        thresholdParameterMasters.setKeyElement( thresholdParameterFetchedFromUI.getKeyElement() );
        thresholdParameterMasters.setValue( thresholdParameterFetchedFromUI.getValue() );
        thresholdParameterMasters.setIsEnabled( thresholdParameterFetchedFromUI.getIsEnabled() );
        thresholdParameterMasters.setIsDeleted( thresholdParameterFetchedFromUI.getIsDeleted() );
        thresholdParameterMasters.setCreatedBy( thresholdParameterFetchedFromUI.getCreatedBy() );
        thresholdParameterMasters.setCreatedTime( thresholdParameterFetchedFromUI.getCreatedTime() );
        thresholdParameterMasters.setModifiedBy( thresholdParameterFetchedFromUI.getModifiedBy() );
        thresholdParameterMasters.setModifiedTime( thresholdParameterFetchedFromUI.getModifiedTime() );
        thresholdParameterMasters.setIsActive( thresholdParameterFetchedFromUI.getIsActive() );

        return thresholdParameterMasters;
    }

    @Override
    public List<ThresholdParameterMasters> mapThresholdMasterDtoToThresholdParameterMasters(List<ThresholdMasterDto> thresholdParameterFetchedFromUI) {
        if ( thresholdParameterFetchedFromUI == null ) {
            return null;
        }

        List<ThresholdParameterMasters> list = new ArrayList<ThresholdParameterMasters>( thresholdParameterFetchedFromUI.size() );
        for ( ThresholdMasterDto thresholdMasterDto : thresholdParameterFetchedFromUI ) {
            list.add( mapThresholdMasterDtoToThresholdParameterMasters( thresholdMasterDto ) );
        }

        return list;
    }

    @Override
    public List<ThresholdMasterDto> mapThresholdParameterMastersToThresholdMasterDto(List<ThresholdParameterMasters> thresholdParameterSavedToDb) {
        if ( thresholdParameterSavedToDb == null ) {
            return null;
        }

        List<ThresholdMasterDto> list = new ArrayList<ThresholdMasterDto>( thresholdParameterSavedToDb.size() );
        for ( ThresholdParameterMasters thresholdParameterMasters : thresholdParameterSavedToDb ) {
            list.add( mapThresholdParameterMastersToThresholdMasterDto( thresholdParameterMasters ) );
        }

        return list;
    }

    @Override
    public List<ThresholdMasterDto> mapThresholdParameterToThresholdMasterDto(Iterable<ThresholdParameterMasters> thresholdParameterSavedToDb) {
        if ( thresholdParameterSavedToDb == null ) {
            return null;
        }

        List<ThresholdMasterDto> list = new ArrayList<ThresholdMasterDto>();
        for ( ThresholdParameterMasters thresholdParameterMasters : thresholdParameterSavedToDb ) {
            list.add( mapThresholdParameterMastersToThresholdMasterDto( thresholdParameterMasters ) );
        }

        return list;
    }

    private Integer thresholdParameterFetchedFromDbWattageTechnologyMasterWattage(ThresholdParameterMasters thresholdParameterMasters) {
        if ( thresholdParameterMasters == null ) {
            return null;
        }
        WattageTechnologyMaster wattageTechnologyMaster = thresholdParameterMasters.getWattageTechnologyMaster();
        if ( wattageTechnologyMaster == null ) {
            return null;
        }
        Integer wattage = wattageTechnologyMaster.getWattage();
        if ( wattage == null ) {
            return null;
        }
        return wattage;
    }

    private String thresholdParameterFetchedFromDbWattageTechnologyMasterTechnology(ThresholdParameterMasters thresholdParameterMasters) {
        if ( thresholdParameterMasters == null ) {
            return null;
        }
        WattageTechnologyMaster wattageTechnologyMaster = thresholdParameterMasters.getWattageTechnologyMaster();
        if ( wattageTechnologyMaster == null ) {
            return null;
        }
        String technology = wattageTechnologyMaster.getTechnology();
        if ( technology == null ) {
            return null;
        }
        return technology;
    }

    private Integer thresholdParameterFetchedFromDbWattageTechnologyMasterWattageId(ThresholdParameterMasters thresholdParameterMasters) {
        if ( thresholdParameterMasters == null ) {
            return null;
        }
        WattageTechnologyMaster wattageTechnologyMaster = thresholdParameterMasters.getWattageTechnologyMaster();
        if ( wattageTechnologyMaster == null ) {
            return null;
        }
        Integer wattageId = wattageTechnologyMaster.getWattageId();
        if ( wattageId == null ) {
            return null;
        }
        return wattageId;
    }

    protected WattageTechnologyMaster thresholdMasterDtoToWattageTechnologyMaster(ThresholdMasterDto thresholdMasterDto) {
        if ( thresholdMasterDto == null ) {
            return null;
        }

        WattageTechnologyMaster wattageTechnologyMaster = new WattageTechnologyMaster();

        wattageTechnologyMaster.setTechnology( thresholdMasterDto.getTechnology() );
        wattageTechnologyMaster.setWattageId( thresholdMasterDto.getWattageId() );
        wattageTechnologyMaster.setWattage( thresholdMasterDto.getWattage() );

        return wattageTechnologyMaster;
    }
}
