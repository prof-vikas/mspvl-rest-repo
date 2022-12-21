package com.sipl.mspvl.dao.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.dtos.ThresholdMasterDto;
import com.sipl.mspvl.response.ThresholdMasterApiResponse;

@RestController
@RequestMapping("/wattage")
@CrossOrigin(origins = "*")
public interface ThresholdMasterController {
    @GetMapping("/threshold/{wattage}/{technology}")
    ResponseEntity<ThresholdMasterApiResponse> getThresholdParametersValueBasedOnTechnology(
	    @PathVariable Integer wattage, @PathVariable String technology);

    @PutMapping("/update")
    ResponseEntity<ThresholdMasterApiResponse> updateThresholdParametersValueBasedOnTechnology(
	    @RequestBody List<ThresholdMasterDto> thresholdMasterDto);

    @PostMapping("")
    ResponseEntity<ThresholdMasterApiResponse> addThresholdDataBasedOnWattageAndTechnology(
	    @RequestBody List<ThresholdMasterDto> thresholdMasterDto);
}
