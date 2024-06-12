package com.sipl.mspvl.dao.controllers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.controllers.DeviceController;
import com.sipl.mspvl.dao.service.DeviceService;
import com.sipl.mspvl.dtos.DeviceDto;
import com.sipl.mspvl.response.DeviceApiResponse;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class DeviceControllerImpl implements DeviceController {

	@Autowired
	private DeviceService deviceService;

	@Override
	public ResponseEntity<DeviceApiResponse> approved(DeviceDto deviceDto) {
		log.info("<<start>>approved endpoint called <<start>>");
		ResponseEntity<DeviceApiResponse> responseEntity = new ResponseEntity<>(deviceService.approved(deviceDto), HttpStatus.OK);
		log.info("<<end>> approved endpoint <<end>>");
		return responseEntity;
	}

	@Override
    public ResponseEntity<DeviceApiResponse> getAllDevice() {
	return new ResponseEntity<>(deviceService.getAllDevice(), HttpStatus.OK);
    }
}
