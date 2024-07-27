package com.sipl.mspvl.mappers;

import java.util.List;
import java.util.stream.Collectors;

import org.mapstruct.Mapper;

import com.sipl.mspvl.dao.entities.DeviceMaster;
import com.sipl.mspvl.dtos.DeviceDto;

@Mapper(componentModel = "spring")
public interface DeviceMasterMapper {

	public default List<DeviceDto> mapDeviceMasterDtosToDeviceMasters(List<DeviceMaster> deviceMasterList) {
		return deviceMasterList.stream().map(this::mapDeviceMasterToDeviceDto).collect(Collectors.toList());
	}

	default DeviceDto mapDeviceMasterToDeviceDto(DeviceMaster deviceMaster) {
		if (deviceMaster == null) {
			return null;
		}

		DeviceDto deviceDto = new DeviceDto();
		deviceDto.setDeviceNameAndroid(deviceMaster.getDeviceNameFromAndroid());
		deviceDto.setDeviceName(deviceMaster.getDeviceName());
		deviceDto.setIsActive(deviceMaster.getIsActive());
		deviceDto.setIsApproved(deviceMaster.getIsApproved());

		return deviceDto;
	}
}
