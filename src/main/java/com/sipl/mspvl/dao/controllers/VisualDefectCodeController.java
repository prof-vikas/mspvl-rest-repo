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

import com.sipl.mspvl.dtos.VisualDefectCodeDto;
import com.sipl.mspvl.response.VisualDefectCodeApiResponse;

@RestController
@RequestMapping("/visual")
@CrossOrigin(origins = "*")
public interface VisualDefectCodeController {
    @GetMapping()
    ResponseEntity<VisualDefectCodeApiResponse> getAll();

    @GetMapping("/{id}")
    ResponseEntity<VisualDefectCodeApiResponse> getById(@PathVariable Integer id);

    @PostMapping("")
    ResponseEntity<VisualDefectCodeApiResponse> add(@RequestBody VisualDefectCodeDto visualDefectCodeDto);

//    @PutMapping("/update")
//    public ResponseEntity<VisualDefectCodeApiResponse> updateVisualDefectCode(
//            @RequestBody VisualDefectCodeDto VisualDefectCodeDtoTobeUpdated);

    @DeleteMapping("/{id}")
    ResponseEntity<VisualDefectCodeApiResponse> deleteById(@PathVariable Integer id);
}
