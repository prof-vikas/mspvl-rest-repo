package com.sipl.mspvl.dao.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.dtos.EmailDto;
import com.sipl.mspvl.response.EmailApiResponse;

@RestController
@RequestMapping("/email")
@CrossOrigin(origins = "*")
public interface EmailMasterController {

	@GetMapping("")
	ResponseEntity<EmailApiResponse> getAll();

	@PostMapping("/add")
	ResponseEntity<EmailApiResponse> add(@RequestBody EmailDto emailDto);

	@DeleteMapping("/delete/{id}")
	ResponseEntity<EmailApiResponse> deleteById(@PathVariable Integer id);
	
	@PutMapping("/update")
    ResponseEntity<EmailApiResponse> update(@RequestBody EmailDto userDto);
}
