package com.sipl.mspvl.dao.controllers;

import java.util.Optional;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.response.TransactionsApiResponse;

@RestController
@RequestMapping("/transactionReport")
@CrossOrigin(origins = "*")

public interface TransactionReportController {

	@GetMapping("/receiveRequestToRetrievePreElTransactions/")
	ResponseEntity<TransactionsApiResponse> receiveRequestToRetrievePreElTransactions(@RequestParam String userId,
			@RequestParam String barcode, @RequestParam Optional<Integer> pageNum,
			@RequestParam Optional<Integer> pageSize);

	/*
	 * @GetMapping("/retrieveReportTransactions/{userId}")
	 * ResponseEntity<TransactionReportApiResponse>
	 * retrieveReportTransactions(@PathVariable Integer userId);
	 */
	@GetMapping("/getTransactionInFile")
	ResponseEntity<Resource> retrieveTransactionsInFile(@RequestParam String filePath);

}
