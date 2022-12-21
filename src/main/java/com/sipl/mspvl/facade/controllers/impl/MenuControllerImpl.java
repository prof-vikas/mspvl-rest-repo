package com.sipl.mspvl.facade.controllers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.facade.controllers.MenuController;
import com.sipl.mspvl.facade.service.MenuService;
import com.sipl.mspvl.response.AboutApiResponse;
import com.sipl.mspvl.response.ContactApiResponse;

@Service
public class MenuControllerImpl implements MenuController {
    @Autowired
    private MenuService menuService;

    public ResponseEntity<AboutApiResponse> getAboutUs() {
	return new ResponseEntity<>(menuService.getCompanyDetails(), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ContactApiResponse> getContactUs() {
	return new ResponseEntity<>(menuService.getContactDetails(), HttpStatus.OK);
    }
}
