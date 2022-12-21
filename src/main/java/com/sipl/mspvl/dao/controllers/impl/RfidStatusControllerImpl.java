package com.sipl.mspvl.dao.controllers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.controllers.RfidStatusController;
import com.sipl.mspvl.dao.service.RfidStatusService;
import com.sipl.mspvl.dao.service.sp.response.RfidStatusApiResponse;
import com.sipl.mspvl.dtos.RfidStatusModuleStatusDto;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class RfidStatusControllerImpl implements RfidStatusController {
    @Autowired
    private RfidStatusService rfidStatusService;

    @Override
    public ResponseEntity<RfidStatusApiResponse> getRfidStatus() {
	log.info("<<start>>getRfidStatus endpoint called <<start>>");
	ResponseEntity<RfidStatusApiResponse> responseEntity = new ResponseEntity<>(rfidStatusService.getRfidStatus(),
		HttpStatus.OK);
	log.info("<<end>>getRfidStatus<<end>>");
	return responseEntity;
    }

    @Override
    public ResponseEntity<RfidStatusApiResponse> updateRfidStatus(RfidStatusModuleStatusDto rfidStatusModuleStatusDto) {
	log.info("<<start>>updateRfidStatus endpoint called <<start>>");
	ResponseEntity<RfidStatusApiResponse> responseEntity = new ResponseEntity<>(rfidStatusService.updateRfidStatus(rfidStatusModuleStatusDto),
		HttpStatus.OK);
	log.info("<<end>>updateRfidStatus<<end>>");
	return responseEntity;
    }
}
