package com.sipl.mspvl.dao.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.dtos.ThresholdParameterDto;
import com.sipl.mspvl.response.ThresholdApiResponse;

@RestController
@RequestMapping("/threshold")
@CrossOrigin(origins = "*")
public interface ThresholdParameterController {
    @GetMapping("/getThresholdparameter")
    ResponseEntity<ThresholdApiResponse> getThresholdParameters();

    @PutMapping("/updateThresholdparameter")
    ResponseEntity<ThresholdApiResponse> updateThresholdParameterValue(
	    @RequestBody ThresholdParameterDto thresholdParameterDto);
}
