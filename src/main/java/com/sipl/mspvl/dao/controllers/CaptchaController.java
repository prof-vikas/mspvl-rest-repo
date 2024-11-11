package com.sipl.mspvl.dao.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.response.CaptchaApiResponse;

@RestController
@RequestMapping("/captcha")
@CrossOrigin(origins = "*")
public interface CaptchaController {
	 @GetMapping("/userId")
	    ResponseEntity<CaptchaApiResponse> createcaptcha(@RequestParam String userId);

}
