package com.sipl.mspvl.dao.controllers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.controllers.ToleranceController;
import com.sipl.mspvl.dao.service.ToleranceService;
import com.sipl.mspvl.dtos.ToleranceDto;
import com.sipl.mspvl.response.ToleranceApiResponse;

@Service
public class ToleranceControllerImpl implements ToleranceController {

    @Autowired
    private ToleranceService toleranceService;

    @Override
    public ResponseEntity<ToleranceApiResponse> getActiveTolerance() {
	return new ResponseEntity<>(toleranceService.getActiveTolerance(), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ToleranceApiResponse> updateThresholdTolerance(ToleranceDto toleranceDto) {
	return new ResponseEntity<>(toleranceService.updateThresholdTolerance(toleranceDto), HttpStatus.OK);
    }
}
