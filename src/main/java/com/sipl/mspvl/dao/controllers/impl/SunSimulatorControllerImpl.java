package com.sipl.mspvl.dao.controllers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.controllers.SunSimulatorController;
import com.sipl.mspvl.dao.service.SunSimulatorService;
import com.sipl.mspvl.dtos.SunSimulatorDto;
import com.sipl.mspvl.response.SunSimulatorApiResponse;

@Service
public class SunSimulatorControllerImpl implements SunSimulatorController {
    @Autowired
    private SunSimulatorService sunSimulatorService;

    @Override
    public ResponseEntity<SunSimulatorApiResponse> getAll() {
	return new ResponseEntity<>(sunSimulatorService.getAll(), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<SunSimulatorApiResponse> update(SunSimulatorDto sunSimulatorDto) {
	return new ResponseEntity<>(sunSimulatorService.updateSunSimulatorStatus(sunSimulatorDto), HttpStatus.OK);
    }
}
