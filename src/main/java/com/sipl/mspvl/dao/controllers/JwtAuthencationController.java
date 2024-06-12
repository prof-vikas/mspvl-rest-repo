package com.sipl.mspvl.dao.controllers;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.request.JwtRequest;
import com.sipl.mspvl.response.JwtAuthResponse;
@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "*")
public interface JwtAuthencationController {

	@PostMapping("/login")
	public JwtAuthResponse createAuthenticationToken(@RequestBody JwtRequest request) throws Exception;
	
	@GetMapping("/getJwtRequest")
	public JwtRequest getJwtRequestFromCache(@RequestParam String cacheKey);
}
