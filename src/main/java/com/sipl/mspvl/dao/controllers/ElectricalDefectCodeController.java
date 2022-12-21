package com.sipl.mspvl.dao.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.dtos.ElectricalDefectCodeDto;
import com.sipl.mspvl.response.ElectricalDefectCodeApiResponse;

@RestController
@RequestMapping("/electrical")
@CrossOrigin(origins = "*")
public interface ElectricalDefectCodeController {
    @GetMapping()
    ResponseEntity<ElectricalDefectCodeApiResponse> getAll();

    @GetMapping("/{id}")
    ResponseEntity<ElectricalDefectCodeApiResponse> getById(@PathVariable Integer id);

    @PostMapping("")
    ResponseEntity<ElectricalDefectCodeApiResponse> add(
	    @RequestBody ElectricalDefectCodeDto electricalDefectCodeDtoToBeAdded);

//    @PutMapping("/update")
//    public ResponseEntity<ElectricalDefectCodeApiResponse> updateElectricalDefectCode(
//            @RequestBody ElectricalDefectCodeDto electricalDefectCodeDtoTobeUpdated);

    @DeleteMapping("/{id}")
    ResponseEntity<ElectricalDefectCodeApiResponse> deleteById(@PathVariable Integer id);
}
