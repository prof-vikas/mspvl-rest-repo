package com.sipl.mspvl.dao.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.dtos.GlobalThresholdParameterMasterDto;
import com.sipl.mspvl.response.GlobalThresholdParameterApiResponse;

@RestController
@RequestMapping("/globalThreshold")
@CrossOrigin(origins = "*")
public interface GlobalThresholdParameterController {

	@GetMapping("/getGlobalThresholdparameter")
	ResponseEntity<GlobalThresholdParameterApiResponse> getGlobalThresholdParametersValue();

	@PutMapping("/update")
	ResponseEntity<GlobalThresholdParameterApiResponse> updateGlobalThresholdParametersValue(
			@RequestBody List<GlobalThresholdParameterMasterDto> globalThresholdParameterMasterDtos);
}
