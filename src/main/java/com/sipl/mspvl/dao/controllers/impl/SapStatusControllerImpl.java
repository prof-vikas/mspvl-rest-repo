package com.sipl.mspvl.dao.controllers.impl;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.controllers.SapStatusController;
import com.sipl.mspvl.dao.entities.CommonInterface;
import com.sipl.mspvl.dao.service.SapStatusService;
import com.sipl.mspvl.dtos.SAPStatusDto;
import com.sipl.mspvl.response.SAPStatusApiResponse;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SapStatusControllerImpl implements SapStatusController {

	@Autowired
	private SapStatusService sapStatusService;

	@Override
	public ResponseEntity<SAPStatusApiResponse> updateSapStatus(SAPStatusDto sapStatusDto) {
		log.info("<<start>>updateSapStatus endpoint called <<start>>");
		ResponseEntity<SAPStatusApiResponse> responseEntity = new ResponseEntity<>(
				sapStatusService.updateSapStatus(sapStatusDto), HttpStatus.OK);
		log.info("<<end>>updateSapStatus<<end>>");
		return responseEntity;
	}

	@Override
	public ResponseEntity<SAPStatusApiResponse> getSapStatus() {
		log.info("<<start>>getSapStatus endpoint called <<start>>");
		ResponseEntity<SAPStatusApiResponse> responseEntity = new ResponseEntity<>(sapStatusService.getRfidStatus(),
				HttpStatus.OK);
		log.info("<<end>>getSapStatus<<end>>");
		return responseEntity;
	}

	@Override
	public ResponseEntity<Page<CommonInterface>> searchSAPInterfaces(String barcode, LocalDateTime startDate,
			LocalDateTime endDate, int page, Integer requestTypeId, int size) {
		log.info("<<start>>searchSAPInterfaces endpoint called <<start>>");

		Page<CommonInterface> result = sapStatusService.searchSAPInterfaces(barcode, startDate, endDate, page,
				requestTypeId, size);

		log.info("Returning {} records in response.", result.getTotalElements());
		log.info("<<end>>searchSAPInterfaces<<end>>");
		return ResponseEntity.ok(result);

	}
}
