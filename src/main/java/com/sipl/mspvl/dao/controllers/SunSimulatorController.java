package com.sipl.mspvl.dao.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.dtos.SunSimulatorDto;
import com.sipl.mspvl.response.SunSimulatorApiResponse;

@RestController
@RequestMapping("/sunsim")
@CrossOrigin(origins = "*")
public interface SunSimulatorController {
    @GetMapping("")
    ResponseEntity<SunSimulatorApiResponse> getAll();

    @PutMapping("")
    ResponseEntity<SunSimulatorApiResponse> update(@RequestBody SunSimulatorDto sunSimulatorDto);
}
