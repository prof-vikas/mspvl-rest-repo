package com.sipl.mspvl.dao.controllers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.controllers.UserController;
import com.sipl.mspvl.dao.service.UserService;
import com.sipl.mspvl.dtos.UserDto;
import com.sipl.mspvl.response.UserApiResponse;

@Service
public class UserControllerImpl implements UserController {
    @Autowired
    private UserService userService;

    @Override
    public ResponseEntity<UserApiResponse> validateUser(String userId, String password) {
	return userService.validateUser(userId, password);
    }

    @Override
    public ResponseEntity<UserApiResponse> getAll() {
	return new ResponseEntity<>(userService.getAll(), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<UserApiResponse> getById(Integer id) {
	return new ResponseEntity<>(userService.getById(id), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<UserApiResponse> add(UserDto userDto) {
	return new ResponseEntity<>(userService.add(userDto), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<UserApiResponse> update(UserDto userDto) {
	return new ResponseEntity<>(userService.update(userDto), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<UserApiResponse> deleteById(Integer userId) {
	return new ResponseEntity<>(userService.deleteById(userId), HttpStatus.OK);
    }

	@Override
	public ResponseEntity<UserApiResponse> deleteFromCache(String userId) {
		// TODO Auto-generated method stub
		return new ResponseEntity<>(userService.deleteFromCache(userId), HttpStatus.OK);
    }
}
