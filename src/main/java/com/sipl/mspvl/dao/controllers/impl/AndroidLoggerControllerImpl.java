package com.sipl.mspvl.dao.controllers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.sipl.mspvl.dao.controllers.AndroidLoggerController;
import com.sipl.mspvl.dao.service.AndroidLoggerService;
import com.sipl.mspvl.request.AndroidRequest;
import com.sipl.mspvl.response.AndroidRequestApiResponse;



@Component
public class AndroidLoggerControllerImpl implements AndroidLoggerController {

	@Autowired
	private AndroidLoggerService androidLoggerService;

	@Override
	public ResponseEntity<AndroidRequestApiResponse> addLog(AndroidRequest androidRequest) {
		return new ResponseEntity<>(androidLoggerService.addLog(androidRequest), HttpStatus.OK);
	}

}
