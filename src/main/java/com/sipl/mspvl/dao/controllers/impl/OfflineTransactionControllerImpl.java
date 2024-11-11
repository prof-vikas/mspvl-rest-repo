package com.sipl.mspvl.dao.controllers.impl;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.sipl.mspvl.dao.controllers.OfflineTransactionController;
import com.sipl.mspvl.dao.service.OfflineTransactionService;
import com.sipl.mspvl.request.OfflineTransactionRequest;
import com.sipl.mspvl.response.ApiResponseDTO;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class OfflineTransactionControllerImpl implements OfflineTransactionController {

	private final OfflineTransactionService offlineTransactionService;
	    
	@Override
	public ResponseEntity<ApiResponseDTO<?>> addOfflineGradingTransactions(
			List<OfflineTransactionRequest> offlineTransactionRequest) {
		return ResponseEntity.ok(offlineTransactionService.addOfflineGradingTransactions(offlineTransactionRequest));
	}
}
