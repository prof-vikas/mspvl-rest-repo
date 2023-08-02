package com.sipl.mspvl.dao.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

}
