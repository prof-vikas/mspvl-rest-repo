package com.sipl.mspvl.dao.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.dtos.DeviceDto;
import com.sipl.mspvl.response.DeviceApiResponse;
import com.sipl.mspvl.response.GradeApiResponse;

@RestController
@RequestMapping("/device")
@CrossOrigin(origins = "*")
public interface DeviceController {

	@PutMapping("/approved")
	ResponseEntity<DeviceApiResponse> approved(@RequestBody DeviceDto deviceDto);

	@GetMapping("")
	ResponseEntity<DeviceApiResponse> getAllDevice();
}
