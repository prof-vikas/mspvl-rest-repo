package com.sipl.mspvl.dao.controllers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.sipl.mspvl.dao.controllers.CaptchaController;
import com.sipl.mspvl.dao.service.CaptchaService;

@Component
public class CaptchaControllerImpl implements CaptchaController {
	
	@Autowired
	private CaptchaService captchaService;
	
	@Override
	public ResponseEntity<String> createcaptcha(String userId) {
		 return captchaService.generateCaptcha(userId);
	}
}
