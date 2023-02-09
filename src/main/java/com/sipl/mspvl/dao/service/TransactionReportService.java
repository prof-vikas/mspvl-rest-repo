package com.sipl.mspvl.dao.service;

import java.util.Optional;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.response.TransactionsApiResponse;

@Service
public interface TransactionReportService  {
	
	
	/* TransactionReportApiResponse retrieveReportTransactions(Integer userId); */
	
	ResponseEntity<Resource> retrieveTransactionsInFile(String filePath);

	TransactionsApiResponse receiveRequestToRetrievePreElTransactions(String userId, String barcode, Optional<Integer> pageNum,
			Optional<Integer> pageSize);

}
