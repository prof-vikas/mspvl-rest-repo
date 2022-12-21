package com.sipl.mspvl.dao.controllers.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.controllers.GlobalThresholdParameterController;
import com.sipl.mspvl.dao.service.GlobalThresholdParameterService;
import com.sipl.mspvl.dtos.GlobalThresholdParameterMasterDto;
import com.sipl.mspvl.response.GlobalThresholdParameterApiResponse;

@Service
public class GlobalThresholdParameterControllerImpl implements GlobalThresholdParameterController {

	@Autowired
	private GlobalThresholdParameterService globalThresholdParameterService;

	@Override
	public ResponseEntity<GlobalThresholdParameterApiResponse> getGlobalThresholdParametersValue() {
		return new ResponseEntity<>(globalThresholdParameterService.getGlobalThresholdParametersValue(), HttpStatus.OK);
	}

	@Override
	public ResponseEntity<GlobalThresholdParameterApiResponse> updateGlobalThresholdParametersValue(
			List<GlobalThresholdParameterMasterDto> globalThresholdParameterMasterDtos) {
		return new ResponseEntity<>(globalThresholdParameterService
				.updateGlobalThresholdParametersValue(globalThresholdParameterMasterDtos), HttpStatus.OK);
	}

}
