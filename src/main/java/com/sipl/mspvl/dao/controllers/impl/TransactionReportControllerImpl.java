package com.sipl.mspvl.dao.controllers.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.sipl.mspvl.dao.controllers.TransactionReportController;
import com.sipl.mspvl.dao.service.TransactionReportService;
import com.sipl.mspvl.response.TransactionReportApiResponse;
import com.sipl.mspvl.response.TransactionsApiResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component

public class TransactionReportControllerImpl implements TransactionReportController {

	@Autowired
	private TransactionReportService transactionReportService;

	/*
	 * @Override public ResponseEntity<TransactionReportApiResponse>
	 * retrieveReportTransactions(Integer userId) {
	 * log.info("<<start>> retrieveReportTransactions endpoint called <<start>>");
	 * ResponseEntity<TransactionReportApiResponse> responseEntity = new
	 * ResponseEntity<>(
	 * transactionReportService.retrieveReportTransactions(userId), HttpStatus.OK);
	 * log.info("<<end>> retrieveReportTransactions <<end>>"); return
	 * responseEntity; }
	 */
	@Override
	public ResponseEntity<Resource> retrieveTransactionsInFile(String filePath) {
		log.info("<<start>> retrieveTransactionsInFile endpoint called <<start>>");
		ResponseEntity<Resource> resource = transactionReportService.retrieveTransactionsInFile(filePath);
		log.info("<<end>> retrieveTransactionsInFile <<end>>");
		return resource;
	}

	@Override
	public ResponseEntity<TransactionsApiResponse> receiveRequestToRetrievePreElTransactions(String userId,
			String barcode, Optional<Integer> pageNum, Optional<Integer> pageSize) {
		log.info("<<start>> receiveRequestToRetrievePreElTransactions endpoint called <<start>>");
		ResponseEntity<TransactionsApiResponse> responseEntity = new ResponseEntity<>(
				transactionReportService.receiveRequestToRetrievePreElTransactions(userId, barcode, pageNum, pageSize),
				HttpStatus.OK);
		log.info("<<end>> receiveRequestToRetrievePreElTransactions <<end>>");
		return responseEntity;
	}

}
