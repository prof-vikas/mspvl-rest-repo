package com.sipl.mspvl.dao.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.request.OfflineTransactionRequest;
import com.sipl.mspvl.response.ApiResponseDTO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@RestController
@RequestMapping("api/v1/offline-grading")
@CrossOrigin(origins = "*")
@Api(tags = "Offline Grading Transaction")
public interface OfflineTransactionController {

	@ApiOperation(value = "Adds Offline Grading Transactions")
	@PostMapping("/transaction")
	ResponseEntity<ApiResponseDTO<?>> addOfflineGradingTransactions(@RequestBody List<OfflineTransactionRequest> offlineTransactionRequest);
}

