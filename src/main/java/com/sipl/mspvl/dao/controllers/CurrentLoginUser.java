package com.sipl.mspvl.dao.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.response.CurrentLoginUserApiResponse;

@RestController
@RequestMapping("/currentloginuser")
@CrossOrigin(origins = "*")
public interface CurrentLoginUser {

	@GetMapping("")
	ResponseEntity<CurrentLoginUserApiResponse> getAllCurrentLoginUser();

	@DeleteMapping("/adminlogout/{userId}")
	ResponseEntity<CurrentLoginUserApiResponse> deleteFromCache(@PathVariable String userId);
}
