package com.sipl.mspvl.dao.controllers.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.controllers.ModuleLineController;
import com.sipl.mspvl.dao.entities.Block;
import com.sipl.mspvl.dao.repositories.BlockRespository;
import com.sipl.mspvl.dao.service.ModuleLineService;
import com.sipl.mspvl.response.ModuleLineApiResponse;

@Service
public class ModuleLineControllerImpl implements ModuleLineController {
    @Autowired
    private ModuleLineService moduleLineService;

    @Autowired
    private BlockRespository blockRespository;

    @Override
    public ResponseEntity<ModuleLineApiResponse> getAll() {
	return new ResponseEntity<>(moduleLineService.getAll(), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<List<Block>> getAllBlocks() {
	return new ResponseEntity<>((List<Block>) blockRespository.findAll(), HttpStatus.OK);
    }
}
