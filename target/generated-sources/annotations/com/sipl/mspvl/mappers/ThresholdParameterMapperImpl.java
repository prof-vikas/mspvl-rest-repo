package com.sipl.mspvl.mappers;

import com.sipl.mspvl.dao.entities.ThresholdParameter;
import com.sipl.mspvl.dtos.ThresholdParameterDto;
import javax.annotation.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2024-07-05T11:16:33+0530",
    comments = "version: 1.3.0.Beta2, compiler: javac, environment: Java 1.8.0_144 (Oracle Corporation)"
)
@Component
public class ThresholdParameterMapperImpl implements ThresholdParameterMapper {

    @Override
    public ThresholdParameterDto mapThresholdParameterToThresholdParameterDto(ThresholdParameter thresholdParameterFetchedFromDb) {
        if ( thresholdParameterFetchedFromDb == null ) {
            return null;
        }

        ThresholdParameterDto thresholdParameterDto = new ThresholdParameterDto();

        thresholdParameterDto.setId( thresholdParameterFetchedFromDb.getId() );
        thresholdParameterDto.setVoc( thresholdParameterFetchedFromDb.getVoc() );
        thresholdParameterDto.setIsc( thresholdParameterFetchedFromDb.getIsc() );
        thresholdParameterDto.setFf( thresholdParameterFetchedFromDb.getFf() );
        thresholdParameterDto.setRshunt( thresholdParameterFetchedFromDb.getRshunt() );
        thresholdParameterDto.setRseries( thresholdParameterFetchedFromDb.getRseries() );
        thresholdParameterDto.setModuleEfficiency( thresholdParameterFetchedFromDb.getModuleEfficiency() );
        thresholdParameterDto.setModTemp( thresholdParameterFetchedFromDb.getModTemp() );
        thresholdParameterDto.setAmbientTemp( thresholdParameterFetchedFromDb.getAmbientTemp() );
        thresholdParameterDto.setVocLessThanThreshold( thresholdParameterFetchedFromDb.getVocLessThanThreshold() );
        thresholdParameterDto.setIscLessThanThreshold( thresholdParameterFetchedFromDb.getIscLessThanThreshold() );
        thresholdParameterDto.setFfLessThanThreshold( thresholdParameterFetchedFromDb.getFfLessThanThreshold() );
        thresholdParameterDto.setRshuntLessThanThreshold( thresholdParameterFetchedFromDb.getRshuntLessThanThreshold() );
        thresholdParameterDto.setRseriesLessThanThreshold( thresholdParameterFetchedFromDb.getRseriesLessThanThreshold() );
        thresholdParameterDto.setModEffLessThanThreshold( thresholdParameterFetchedFromDb.getModEffLessThanThreshold() );
        thresholdParameterDto.setModTempLessThanThreshold( thresholdParameterFetchedFromDb.getModTempLessThanThreshold() );
        thresholdParameterDto.setAmbientTempLessThanThreshold( thresholdParameterFetchedFromDb.getAmbientTempLessThanThreshold() );
        thresholdParameterDto.setIsActive( thresholdParameterFetchedFromDb.getIsActive() );
        thresholdParameterDto.setModifiedTime( thresholdParameterFetchedFromDb.getModifiedTime() );
        thresholdParameterDto.setModifiedBy( thresholdParameterFetchedFromDb.getModifiedBy() );
        thresholdParameterDto.setCreatedTime( thresholdParameterFetchedFromDb.getCreatedTime() );
        thresholdParameterDto.setCreatedBy( thresholdParameterFetchedFromDb.getCreatedBy() );

        return thresholdParameterDto;
    }

    @Override
    public ThresholdParameter mapThresholdParameterDtoToThresholdParameter(ThresholdParameterDto thresholdParameterDto) {
        if ( thresholdParameterDto == null ) {
            return null;
        }

        ThresholdParameter thresholdParameter = new ThresholdParameter();

        thresholdParameter.setId( thresholdParameterDto.getId() );
        thresholdParameter.setVoc( thresholdParameterDto.getVoc() );
        thresholdParameter.setIsc( thresholdParameterDto.getIsc() );
        thresholdParameter.setFf( thresholdParameterDto.getFf() );
        thresholdParameter.setRshunt( thresholdParameterDto.getRshunt() );
        thresholdParameter.setRseries( thresholdParameterDto.getRseries() );
        thresholdParameter.setModuleEfficiency( thresholdParameterDto.getModuleEfficiency() );
        thresholdParameter.setModTemp( thresholdParameterDto.getModTemp() );
        thresholdParameter.setAmbientTemp( thresholdParameterDto.getAmbientTemp() );
        thresholdParameter.setVocLessThanThreshold( thresholdParameterDto.getVocLessThanThreshold() );
        thresholdParameter.setIscLessThanThreshold( thresholdParameterDto.getIscLessThanThreshold() );
        thresholdParameter.setFfLessThanThreshold( thresholdParameterDto.getFfLessThanThreshold() );
        thresholdParameter.setRshuntLessThanThreshold( thresholdParameterDto.getRshuntLessThanThreshold() );
        thresholdParameter.setRseriesLessThanThreshold( thresholdParameterDto.getRseriesLessThanThreshold() );
        thresholdParameter.setModEffLessThanThreshold( thresholdParameterDto.getModEffLessThanThreshold() );
        thresholdParameter.setModTempLessThanThreshold( thresholdParameterDto.getModTempLessThanThreshold() );
        thresholdParameter.setAmbientTempLessThanThreshold( thresholdParameterDto.getAmbientTempLessThanThreshold() );
        thresholdParameter.setCreatedBy( thresholdParameterDto.getCreatedBy() );
        thresholdParameter.setCreatedTime( thresholdParameterDto.getCreatedTime() );
        thresholdParameter.setModifiedBy( thresholdParameterDto.getModifiedBy() );
        thresholdParameter.setModifiedTime( thresholdParameterDto.getModifiedTime() );
        thresholdParameter.setIsActive( thresholdParameterDto.getIsActive() );

        return thresholdParameter;
    }
}
