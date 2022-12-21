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

import com.sipl.mspvl.dtos.GradeDto;
import com.sipl.mspvl.response.GradeApiResponse;

@RestController
@RequestMapping("/grades")
@CrossOrigin(origins = "*")
public interface GradeController {
    @GetMapping("")
    ResponseEntity<GradeApiResponse> getAll();

    @GetMapping("/{id}")
    ResponseEntity<GradeApiResponse> getById(@PathVariable Integer id);

    @PostMapping("")
    ResponseEntity<GradeApiResponse> add(@RequestBody GradeDto gradeDto);

    @DeleteMapping("/{gradeId}")
    ResponseEntity<GradeApiResponse> deleteById(@PathVariable Integer gradeId);

//	@PutMapping("/id")
//	ResponseEntity<GradeApiResponse> update(@RequestBody GradeDto gradeDto);
}
