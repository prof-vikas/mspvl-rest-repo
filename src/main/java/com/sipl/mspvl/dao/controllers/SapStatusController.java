package com.sipl.mspvl.dao.controllers;

import java.time.LocalDateTime;
import java.util.Date;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.dao.entities.CommonInterface;
import com.sipl.mspvl.dtos.SAPStatusDto;
import com.sipl.mspvl.response.SAPStatusApiResponse;

@RestController
@RequestMapping("/sapStatus")
@CrossOrigin(origins = "*")
public interface SapStatusController {

	@PutMapping("/updateSapStatus")
	ResponseEntity<SAPStatusApiResponse> updateSapStatus(@RequestBody SAPStatusDto sapStatusDto);

	@GetMapping("getSapStatus")
	ResponseEntity<SAPStatusApiResponse> getSapStatus();
	
	@GetMapping("/get-moduleSerialNumber-pagination/")
	public ResponseEntity<Page<CommonInterface>> searchSAPInterfaces(
	        @RequestParam(required = false) String barcode,
	        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
	        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(required = false) Integer requestTypeId,
	        @RequestParam(defaultValue = "10") int size);
}
