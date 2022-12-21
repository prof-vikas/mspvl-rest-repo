package com.sipl.mspvl.dao.controllers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.controllers.ElectricalDefectCodeController;
import com.sipl.mspvl.dao.service.ElectricalDefectCodeService;
import com.sipl.mspvl.dtos.ElectricalDefectCodeDto;
import com.sipl.mspvl.response.ElectricalDefectCodeApiResponse;

@Service
public class ElectricalDefectCodeControllerImpl implements ElectricalDefectCodeController {
    @Autowired
    private ElectricalDefectCodeService electricalDefectCodeService;

    @Override
    public ResponseEntity<ElectricalDefectCodeApiResponse> getAll() {
	return new ResponseEntity<>(electricalDefectCodeService.getAll(), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ElectricalDefectCodeApiResponse> getById(Integer id) {
	return new ResponseEntity<>(electricalDefectCodeService.getById(id), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ElectricalDefectCodeApiResponse> add(
	    ElectricalDefectCodeDto electricalDefectCodeDtoToBeAdded) {
	return new ResponseEntity<>(electricalDefectCodeService.add(electricalDefectCodeDtoToBeAdded), HttpStatus.OK);
    }

//    @Override
//    public ResponseEntity<ElectricalDefectCodeApiResponse> updateElectricalDefectCode(
//            ElectricalDefectCodeDto electricalDefectCodeDtoTobeUpdated) {
//        return new ResponseEntity<>(
//                electricalDefectCodeService.updateElectricalDefectCode(electricalDefectCodeDtoTobeUpdated),
//                HttpStatus.OK);
//    }

    @Override
    public ResponseEntity<ElectricalDefectCodeApiResponse> deleteById(Integer id) {
	return new ResponseEntity<>(electricalDefectCodeService.deleteById(id), HttpStatus.OK);
    }
}
