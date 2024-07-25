package com.sipl.mspvl.dao.controllers.impl;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.sipl.mspvl.dao.controllers.CurrentLoginUser;
import com.sipl.mspvl.dao.service.CurrentLoginUserService;
import com.sipl.mspvl.response.CurrentLoginUserApiResponse;


@Component
public class CurrentLoginUserImpl implements CurrentLoginUser {

	@Autowired
	private CurrentLoginUserService currentLoginUserService;
	
	@Override
	public ResponseEntity<CurrentLoginUserApiResponse> getAllCurrentLoginUser() {
		return new ResponseEntity<>(currentLoginUserService.getAllCurrentLoginUser(), HttpStatus.OK);
	}
	
	@Override
	public ResponseEntity<CurrentLoginUserApiResponse> deleteFromCache(String userId) {
		return new ResponseEntity<>(currentLoginUserService.deleteFromCache(userId), HttpStatus.OK);
	}
}
