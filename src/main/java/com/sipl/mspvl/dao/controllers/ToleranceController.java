package com.sipl.mspvl.dao.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.dtos.ToleranceDto;
import com.sipl.mspvl.response.ToleranceApiResponse;

@RestController
@RequestMapping("/tolerance")
@CrossOrigin(origins = "*")
public interface ToleranceController {
    @GetMapping("/GetTolerance")
    ResponseEntity<ToleranceApiResponse> getActiveTolerance();

    @PutMapping("/UpdateTolerance")
    ResponseEntity<ToleranceApiResponse> updateThresholdTolerance(@RequestBody ToleranceDto toleranceDto);
}
