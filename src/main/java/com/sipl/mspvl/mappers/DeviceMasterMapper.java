package com.sipl.mspvl.mappers;

import java.util.List;

import org.mapstruct.Mapper;

import com.sipl.mspvl.dao.entities.DeviceMaster;
import com.sipl.mspvl.dtos.DeviceDto;

@Mapper(componentModel = "spring")
public interface DeviceMasterMapper {

	

	List<DeviceDto> mapDeviceMastersToDeviceMasterDtos(List<DeviceMaster> deviceMasterList);
}
