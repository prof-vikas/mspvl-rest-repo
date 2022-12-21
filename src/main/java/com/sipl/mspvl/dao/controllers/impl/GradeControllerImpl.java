package com.sipl.mspvl.dao.controllers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.controllers.GradeController;
import com.sipl.mspvl.dao.service.GradeService;
import com.sipl.mspvl.dtos.GradeDto;
import com.sipl.mspvl.response.GradeApiResponse;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class GradeControllerImpl implements GradeController {
    @Autowired
    private GradeService gradeService;

    @Override
    public ResponseEntity<GradeApiResponse> getAll() {
	return new ResponseEntity<>(gradeService.getAll(), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<GradeApiResponse> getById(Integer id) {
	return new ResponseEntity<>(gradeService.getById(id), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<GradeApiResponse> add(GradeDto gradeDto) {
	log.info("inside add method:" + gradeDto);
	return new ResponseEntity<>(gradeService.add(gradeDto), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<GradeApiResponse> deleteById(Integer gradeId) {
	return new ResponseEntity<>(gradeService.deleteById(gradeId), HttpStatus.OK);
    }

//	@Override
//	public ResponseEntity<GradeApiResponse> update(GradeDto gradeDto) {
//		return new ResponseEntity<>(gradeService.update(gradeDto), HttpStatus.OK);
//	}
}
