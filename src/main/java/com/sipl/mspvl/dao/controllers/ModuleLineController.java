package com.sipl.mspvl.dao.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.dao.entities.Block;
import com.sipl.mspvl.response.ModuleLineApiResponse;

@RestController
@RequestMapping("/lines")
@CrossOrigin(origins = "*")
public interface ModuleLineController {
    @GetMapping()
    ResponseEntity<ModuleLineApiResponse> getAll();

    @GetMapping("/blocks")
    ResponseEntity<List<Block>> getAllBlocks();
}
