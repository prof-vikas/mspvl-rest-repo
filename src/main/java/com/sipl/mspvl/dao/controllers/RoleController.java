package com.sipl.mspvl.dao.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.response.RoleApiResponse;

@RestController
@RequestMapping("/role")
@CrossOrigin(origins = "*")
public interface RoleController {
    @GetMapping("")
    ResponseEntity<RoleApiResponse> getAll();

    @GetMapping("/{id}")
    ResponseEntity<RoleApiResponse> getById(@PathVariable Integer id);
}
