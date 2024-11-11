package com.sipl.mspvl.dao.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.dtos.UserDto;
import com.sipl.mspvl.response.UserApiResponse;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "*")
public interface UserController {
    @GetMapping("/validate/{userId}/{password}")
    ResponseEntity<UserApiResponse> validateUser(@PathVariable String userId, @PathVariable String password);

    @GetMapping("")
    ResponseEntity<UserApiResponse> getAll();

    @GetMapping("/{id}")
    ResponseEntity<UserApiResponse> getById(@PathVariable Integer id);

    @PostMapping("")
    ResponseEntity<UserApiResponse> add(@RequestBody UserDto userDto);

    @DeleteMapping("/{userId}")
    ResponseEntity<UserApiResponse> deleteById(@PathVariable Integer userId);

    @PutMapping("")
    ResponseEntity<UserApiResponse> update(@RequestBody UserDto userDto);
    
    @DeleteMapping("/deleteFromCache/{userId}")
    ResponseEntity<UserApiResponse> deleteFromCache(@PathVariable String userId);
}
