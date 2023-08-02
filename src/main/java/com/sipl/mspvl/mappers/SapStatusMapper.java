package com.sipl.mspvl.mappers;

import org.mapstruct.Mapper;

import com.sipl.mspvl.dao.entities.SAPStatus;
import com.sipl.mspvl.dtos.SAPStatusDto;

@Mapper(componentModel = "spring")
public interface SapStatusMapper {

	SAPStatusDto mapSapStatusToSapStatusDto(SAPStatus sapStatus);

	SAPStatus mapSapStatusDtoToSapStatus(SAPStatusDto sapStatusDto);
}
