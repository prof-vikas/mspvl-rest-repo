package com.sipl.mspvl.dao.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.dao.service.sp.response.RfidStatusApiResponse;
import com.sipl.mspvl.dtos.RfidStatusModuleStatusDto;

@RestController
@RequestMapping("/rfidStatus")
@CrossOrigin(origins = "*")
public interface RfidStatusController {
    @GetMapping("/getRfidStatus")
    ResponseEntity<RfidStatusApiResponse> getRfidStatus();

    @PutMapping("/updateRfidStatus")
    ResponseEntity<RfidStatusApiResponse> updateRfidStatus(
	    @RequestBody RfidStatusModuleStatusDto rfidStatusModuleStatusDto);
}
