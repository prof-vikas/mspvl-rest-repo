package com.sipl.mspvl.dao.controllers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.controllers.WattageTechnologyMasterController;
import com.sipl.mspvl.dao.service.WattageTechnologyMasterService;
import com.sipl.mspvl.dtos.WattageTechnologyMasterDto;
import com.sipl.mspvl.response.TechnologyApiResponse;
import com.sipl.mspvl.response.WattageApiResponse;
import com.sipl.mspvl.response.WattageTechnologyMasterApiResponse;

@Service
public class WattageTechnologyMasterControllerImpl implements WattageTechnologyMasterController {
    @Autowired
    private WattageTechnologyMasterService wattageTechnologyMasterService;

    @Override
    public ResponseEntity<WattageTechnologyMasterApiResponse> getAll() {
	return new ResponseEntity<>(wattageTechnologyMasterService.getAll(), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<WattageTechnologyMasterApiResponse> addWattageAndTechnology(
	    WattageTechnologyMasterDto wattageTechnologyMasterDto) {
	return new ResponseEntity<>(wattageTechnologyMasterService.addWattageAndTechnology(wattageTechnologyMasterDto),
		HttpStatus.OK);
    }

    @Override
    public ResponseEntity<WattageApiResponse> getUniqueWattages() {
	return new ResponseEntity<>(wattageTechnologyMasterService.getUniqueWattages(), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<TechnologyApiResponse> getUniqueTechnologies() {
	return new ResponseEntity<>(wattageTechnologyMasterService.getUniqueTechnologies(), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<WattageTechnologyMasterApiResponse> getWattageAndTechnologyDetails(Integer wattage,
	    String technology) {
	return new ResponseEntity<>(wattageTechnologyMasterService.getWattageAndTechnologyDetails(wattage, technology),
		HttpStatus.OK);
    }
}
