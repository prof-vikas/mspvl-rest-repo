package com.sipl.mspvl.dao.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.response.NetworkMonitorApiResponse;

@RestController
@RequestMapping("/networkmonitor")
@CrossOrigin(origins = "*")
public interface NetworkMonitorController {
	
	@GetMapping()
	ResponseEntity<NetworkMonitorApiResponse> getNetwork();
}
