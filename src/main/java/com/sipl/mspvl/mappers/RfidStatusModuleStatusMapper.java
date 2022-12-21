package com.sipl.mspvl.mappers;

import org.mapstruct.Mapper;

import com.sipl.mspvl.dao.entities.RfidModuleStatus;
import com.sipl.mspvl.dtos.RfidStatusModuleStatusDto;

@Mapper(componentModel = "spring")
public interface RfidStatusModuleStatusMapper {
	RfidStatusModuleStatusDto mapRfidModuleStatusToRfidStatusModuleStatusDto(RfidModuleStatus rfidModuleTransaction);

	RfidModuleStatus mapRfidStatusModuleStatusDtoToRfidModuleStatus(
			RfidStatusModuleStatusDto rfidStatusModuleStatusDto);
}
