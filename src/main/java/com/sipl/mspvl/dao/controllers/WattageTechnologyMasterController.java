package com.sipl.mspvl.dao.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.dtos.WattageTechnologyMasterDto;
import com.sipl.mspvl.response.TechnologyApiResponse;
import com.sipl.mspvl.response.WattageApiResponse;
import com.sipl.mspvl.response.WattageTechnologyMasterApiResponse;

@RestController
@RequestMapping("/wattagetechnology")
@CrossOrigin(origins = "*")
public interface WattageTechnologyMasterController {
    @GetMapping("/getAllWattageAndTechnology")
    ResponseEntity<WattageTechnologyMasterApiResponse> getAll();

    @PostMapping("/addWattageAndTechnology")
    ResponseEntity<WattageTechnologyMasterApiResponse> addWattageAndTechnology(
	    @RequestBody WattageTechnologyMasterDto wattageTechnologyMasterDto);

    @GetMapping("/getWattageAndTechnologyDetails/{wattage}/{technology}")
    ResponseEntity<WattageTechnologyMasterApiResponse> getWattageAndTechnologyDetails(@PathVariable Integer wattage,
	    @PathVariable String technology);

    @GetMapping("/getUniqueWattages")
    public ResponseEntity<WattageApiResponse> getUniqueWattages();

    @GetMapping("/getUniqueTechnologies")
    public ResponseEntity<TechnologyApiResponse> getUniqueTechnologies();
}
