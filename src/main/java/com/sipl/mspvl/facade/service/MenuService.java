package com.sipl.mspvl.facade.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.response.AboutApiResponse;
import com.sipl.mspvl.response.ContactApiResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MenuService {
    @Value("${aspvl.menu.AboutUs}")
    private String aboutUs;
    @Value("${aspvl.menu.ContactUS}")
    private String contactUs;

    public AboutApiResponse getCompanyDetails() {
	final AboutApiResponse aboutUsApiResponse = new AboutApiResponse(aboutUs, HttpStatus.OK,
		"company details found", false);
	log.info("AboutUsResponse: " + aboutUsApiResponse);
	return aboutUsApiResponse;
    }

    public ContactApiResponse getContactDetails() {
	log.info("ContactUs: " + contactUs);
	final ContactApiResponse contactUsApiResponse = new ContactApiResponse(contactUs, HttpStatus.OK,
		"contact details found", false);
	log.info("ContactUsResponse: " + contactUsApiResponse);
	return contactUsApiResponse;
    }
}
