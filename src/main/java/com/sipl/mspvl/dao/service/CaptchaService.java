package com.sipl.mspvl.dao.service;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.utilites.CaptchaUtil;

import cn.apiclub.captcha.Captcha;

@Service
public class CaptchaService {
	
	public ResponseEntity<String> generateCaptcha(String userId) {
		Captcha captcha = CaptchaUtil.createCaptcha(240, 70);
		String	captchaAnswer = captcha.getAnswer();
		return ResponseEntity.ok(CaptchaUtil.encodeCaptcha(captcha));
	}
}
