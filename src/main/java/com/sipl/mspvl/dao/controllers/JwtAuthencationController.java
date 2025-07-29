package com.sipl.mspvl.dao.controllers;

import javax.servlet.http.HttpServletRequest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.request.JwtRequest;
import com.sipl.mspvl.response.JwtTokenResponseDTO;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "*")
public interface JwtAuthencationController {

	@PostMapping("/login")
	public ResponseEntity<JwtTokenResponseDTO> createAuthenticationToken(@RequestBody JwtRequest request, HttpServletRequest httpRequest)
			throws Exception;
}
