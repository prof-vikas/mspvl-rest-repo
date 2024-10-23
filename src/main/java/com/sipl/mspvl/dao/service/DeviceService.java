package com.sipl.mspvl.dao.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.entities.DeviceMaster;
import com.sipl.mspvl.dao.entities.UserInterface;
import com.sipl.mspvl.dao.repositories.DeviceRepository;
import com.sipl.mspvl.dao.repositories.UserInterfaceRepository;
import com.sipl.mspvl.dtos.DeviceDto;
import com.sipl.mspvl.mappers.DeviceMasterMapper;
import com.sipl.mspvl.response.DeviceApiResponse;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class DeviceService {

	@Autowired
	private DeviceRepository deviceRepository;

	@Autowired
	private DeviceMasterMapper deviceMasterMapper;

	@Autowired
	private UserInterfaceRepository userInterfaceRepository;
	public DeviceApiResponse approved(DeviceDto deviceDto) {
		log.info("In a Device approved endpoint");
		try {
			Optional<DeviceMaster> deviceDetailsFetchedFroDB = deviceRepository
					.findByDeviceName(deviceDto.getDeviceNameAndroid());
			if (deviceDetailsFetchedFroDB.isPresent()) {
				DeviceMaster deviceMaster = deviceDetailsFetchedFroDB.get();
				deviceMaster.setIsApproved(deviceDto.getIsApproved());
				deviceMaster.setIsActive(deviceDto.getIsActive());

				deviceRepository.save(deviceMaster);
				return new DeviceApiResponse(null, null, HttpStatus.OK, "Device status updated successfully!", false);
			} else {
				return new DeviceApiResponse(null, null, null, "Device details not  found.", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("Device approved JDBCConnectionException: ", e);
		} catch (final Exception e) {
			log.error("Device approved Exception: ", e);
		}
		return new DeviceApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	public DeviceApiResponse getAllDevice() {
		log.info("Device getAllDevice endpoint");
		try {
			final List<DeviceMaster> deviceMasterList = (List<DeviceMaster>) deviceRepository.findAll();
			if (!deviceMasterList.isEmpty()) {
				log.info("Get All Device List");
//				final DeviceApiResponse deviceApiResponse = new DeviceApiResponse(null,
//						deviceMasterMapper.mapDeviceMasterDtosToDeviceMasters(deviceMasterList), HttpStatus.FOUND,
//						"Device list found", true);
				
//				log.debug("Sending Device getAllDevice response: {}", deviceApiResponse);
//				return deviceApiResponse;
				
				  List<DeviceDto> deviceMasterDtos = deviceMasterMapper.mapDeviceMasterDtosToDeviceMasters(deviceMasterList);

		            // Fetch userId for each device based on deviceName from UserInterface
		            for (DeviceDto deviceMasterDto : deviceMasterDtos) {
		                String deviceName = deviceMasterDto.getDeviceName();
		                Optional<UserInterface> userInterfaceOptional = userInterfaceRepository.findByDeviceName(deviceName);
		                if (userInterfaceOptional.isPresent()) {
		                    UserInterface userInterface = userInterfaceOptional.get();
		                    Integer userId = userInterface.getUser().getId();
		                    deviceMasterDto.setUserId(userId);
		                } else {
		                    log.info("No user found for deviceName: {}", deviceName);
		                }
		            }

		            final DeviceApiResponse deviceApiResponse = new DeviceApiResponse(null, deviceMasterDtos, HttpStatus.FOUND,
		                    "Device list found", true);
			} else {
				log.info("Sending Device getAllDevice response: no records found");
				return new DeviceApiResponse(null, null, HttpStatus.NOT_FOUND, "Device list Not found", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("Device getAllDevice JDBCConnectionException: ", e);
		} catch (final Exception e) {
			log.error("Device getAllDevice Exception: ", e);
		}
		return new DeviceApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

}
