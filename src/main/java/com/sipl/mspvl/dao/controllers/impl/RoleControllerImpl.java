package com.sipl.mspvl.dao.controllers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.controllers.RoleController;
import com.sipl.mspvl.dao.service.RoleService;
import com.sipl.mspvl.response.RoleApiResponse;

@Service
public class RoleControllerImpl implements RoleController {
    @Autowired
    private RoleService roleService;

    @Override
    public ResponseEntity<RoleApiResponse> getAll() {
	return new ResponseEntity<>(roleService.getAll(), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<RoleApiResponse> getById(Integer id) {
	return new ResponseEntity<>(roleService.getById(id), HttpStatus.OK);
    }
}
