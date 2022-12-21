package com.sipl.mspvl.dao.controllers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.controllers.VisualDefectCodeController;
import com.sipl.mspvl.dao.service.VisualDefectCodeService;
import com.sipl.mspvl.dtos.VisualDefectCodeDto;
import com.sipl.mspvl.response.VisualDefectCodeApiResponse;

@Service
public class VisualDefectCodeControllerImpl implements VisualDefectCodeController {
    @Autowired
    private VisualDefectCodeService visualDefectCodeService;

    @Override
    public ResponseEntity<VisualDefectCodeApiResponse> getAll() {
        return new ResponseEntity<>(visualDefectCodeService.getAll(), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<VisualDefectCodeApiResponse> getById(Integer id) {
        return new ResponseEntity<>(visualDefectCodeService.getById(id), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<VisualDefectCodeApiResponse> add(VisualDefectCodeDto visualDefectCodeDto) {
        return new ResponseEntity<>(visualDefectCodeService.add(visualDefectCodeDto), HttpStatus.OK);
    }

//    @Override
//    public ResponseEntity<VisualDefectCodeApiResponse> updateVisualDefectCode(
//            VisualDefectCodeDto visualDefectCodeDtoTobeUpdated) {
//        return new ResponseEntity<>(visualDefectCodeService.updateVisualDefectCode(visualDefectCodeDtoTobeUpdated),
//                HttpStatus.OK);
//    }

    @Override
    public ResponseEntity<VisualDefectCodeApiResponse> deleteById(Integer id) {
        // TODO Auto-generated method stub
        return new ResponseEntity<>(visualDefectCodeService.deleteById(id), HttpStatus.OK);
    }
}
