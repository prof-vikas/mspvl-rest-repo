package com.sipl.mspvl.dao.controllers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.controllers.EmailMasterController;
import com.sipl.mspvl.dao.service.EmailService;
import com.sipl.mspvl.dtos.EmailDto;
import com.sipl.mspvl.response.EmailApiResponse;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class EmailMasterControllerImpl implements EmailMasterController {

	@Autowired
	private EmailService emailService;

	@Override
	public ResponseEntity<EmailApiResponse> getAll() {
		log.info("<<start>>getAll endpoint called <<start>>");
		ResponseEntity<EmailApiResponse> responseEntity = new ResponseEntity<>(
				emailService.getAll(), HttpStatus.OK);
		log.info("<<end>> getModuleLineDetails <<end>>");
		return responseEntity;
	}

	@Override
	public ResponseEntity<EmailApiResponse> add(EmailDto emailDto) {
		log.info("<<start>>add endpoint called <<start>>");
		ResponseEntity<EmailApiResponse> responseEntity = new ResponseEntity<>(
				emailService.add(emailDto), HttpStatus.OK);
		log.info("<<end>> add <<end>>");
		return responseEntity;
	}

	@Override
	public ResponseEntity<EmailApiResponse> deleteById(Integer id) {
		log.info("<<start>>deleteById endpoint called <<start>>");
		ResponseEntity<EmailApiResponse> responseEntity = new ResponseEntity<>(
				emailService.deleteById(id), HttpStatus.OK);
		log.info("<<end>> deleteById <<end>>");
		return responseEntity;
	}

	@Override
	public ResponseEntity<EmailApiResponse> update(EmailDto emailDto) {
		log.info("<<start>>update endpoint called <<start>>");
		ResponseEntity<EmailApiResponse> responseEntity = new ResponseEntity<>(
				emailService.update(emailDto), HttpStatus.OK);
		log.info("<<end>> update <<end>>");
		return responseEntity;
	}
}
