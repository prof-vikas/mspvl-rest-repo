package com.sipl.mspvl.dao.controllers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.sipl.mspvl.dao.controllers.CaptchaController;
import com.sipl.mspvl.dao.service.CaptchaService;
import com.sipl.mspvl.response.CaptchaApiResponse;

@Component
public class CaptchaControllerImpl implements CaptchaController {
	
	@Autowired
	private CaptchaService captchaService;
	
	@Override
	public ResponseEntity<CaptchaApiResponse> createcaptcha(String userId) {
		return new ResponseEntity<>(captchaService.generateCaptcha(userId), HttpStatus.OK);
	}

}
