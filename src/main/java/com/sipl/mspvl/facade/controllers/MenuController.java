package com.sipl.mspvl.facade.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.response.AboutApiResponse;
import com.sipl.mspvl.response.ContactApiResponse;

@RestController
@RequestMapping("/menu")
@CrossOrigin(origins = "*")
public interface MenuController {
    @GetMapping("/about")
    ResponseEntity<AboutApiResponse> getAboutUs();

    @GetMapping("/contact")
    ResponseEntity<ContactApiResponse> getContactUs();
}
