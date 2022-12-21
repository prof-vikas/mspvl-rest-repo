package com.sipl.mspvl.mappers;

import java.util.List;

import org.mapstruct.Mapper;

import com.sipl.mspvl.dao.entities.GlobalThresholdParameterMaster;
import com.sipl.mspvl.dtos.GlobalThresholdParameterMasterDto;

@Mapper(componentModel = "spring")
public interface GlobalThresholdParameterMapper {
	GlobalThresholdParameterMasterDto mapGlobalThresholdParameterMasterToGlobalThresholdParameterDto(
			GlobalThresholdParameterMaster globalThresholdParameterMaster);

	GlobalThresholdParameterMaster mapGlobalThresholdParameterDtoToGlobalThresholdParameterMaster(
			GlobalThresholdParameterMasterDto globalThresholdParameterMasterDto);
	
	   List<GlobalThresholdParameterMasterDto> mapGlobalThresholdParameterMasterToGlobalThresholdParameterMasterDtos(
			    List<GlobalThresholdParameterMaster> globalThresholdParameterMasters);
}
