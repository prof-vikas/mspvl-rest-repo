package com.sipl.mspvl.dao.controllers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.controllers.ThresholdParameterController;
import com.sipl.mspvl.dao.service.ThresholdSerivce;
import com.sipl.mspvl.dtos.ThresholdParameterDto;
import com.sipl.mspvl.response.ThresholdApiResponse;

@Service
public class ThresholdParameterControllerImpl implements ThresholdParameterController {
    @Autowired
    private ThresholdSerivce thresholdSerivce;

    @Override
    public ResponseEntity<ThresholdApiResponse> updateThresholdParameterValue(
	    ThresholdParameterDto thresholdParameterDto) {
	return new ResponseEntity<>(thresholdSerivce.updateThresholdParameterValue(thresholdParameterDto),
		HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ThresholdApiResponse> getThresholdParameters() {
	return new ResponseEntity<>(thresholdSerivce.getThresholdParameters(), HttpStatus.OK);
    }
}
