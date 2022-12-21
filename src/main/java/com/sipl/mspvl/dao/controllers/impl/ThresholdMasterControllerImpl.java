package com.sipl.mspvl.dao.controllers.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.controllers.ThresholdMasterController;
import com.sipl.mspvl.dao.service.ThresholdMasterService;
import com.sipl.mspvl.dtos.ThresholdMasterDto;
import com.sipl.mspvl.response.ThresholdMasterApiResponse;
@Service
public class ThresholdMasterControllerImpl implements ThresholdMasterController {
    @Autowired
    private ThresholdMasterService thresholdMasterSerivce;

    @Override
    public ResponseEntity<ThresholdMasterApiResponse> getThresholdParametersValueBasedOnTechnology(Integer wattage,
	    String technology) {
	return new ResponseEntity<>(thresholdMasterSerivce.getThresholdParametersValueBasedOnTechnology(wattage,technology),
		HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ThresholdMasterApiResponse> updateThresholdParametersValueBasedOnTechnology(
	    List<ThresholdMasterDto> thresholdMasterDto) {
	return new ResponseEntity<>(thresholdMasterSerivce.updateThresholdParametersValueBasedOnTechnology(thresholdMasterDto),
		HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ThresholdMasterApiResponse> addThresholdDataBasedOnWattageAndTechnology(
	    List<ThresholdMasterDto> thresholdMasterDto) {
	return new ResponseEntity<>(thresholdMasterSerivce.addThresholdDataBasedOnWattageAndTechnology(thresholdMasterDto),
		HttpStatus.OK);
    }
}
