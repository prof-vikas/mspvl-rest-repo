package com.sipl.mspvl.dao.controllers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.sipl.mspvl.dao.controllers.NetworkMonitorController;
import com.sipl.mspvl.dao.service.NetworkMonitorControllerService;
import com.sipl.mspvl.response.NetworkMonitorApiResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class NetworkMonitorControllerImpl implements NetworkMonitorController{

	@Autowired
	private NetworkMonitorControllerService networkMonitorControllerService; 
	@Override
	public ResponseEntity<NetworkMonitorApiResponse> getNetwork() {
		log.info("<<start>>Network Monitor endpoint called <<start>>");
		ResponseEntity<NetworkMonitorApiResponse> responseEntity = new ResponseEntity<>(
				networkMonitorControllerService.getNetwork(), HttpStatus.OK);
		log.info("<<end>>Network Monitor<<end>>");
		return responseEntity;
	}

}
