package com.sipl.mspvl.mappers;

import org.mapstruct.Mapper;

import com.sipl.mspvl.dao.entities.ThresholdParameter;
import com.sipl.mspvl.dtos.ThresholdParameterDto;

@Mapper(componentModel = "spring")
public interface ThresholdParameterMapper {
    ThresholdParameterDto mapThresholdParameterToThresholdParameterDto(
	    ThresholdParameter thresholdParameterFetchedFromDb);

    ThresholdParameter mapThresholdParameterDtoToThresholdParameter(ThresholdParameterDto thresholdParameterDto);
}
