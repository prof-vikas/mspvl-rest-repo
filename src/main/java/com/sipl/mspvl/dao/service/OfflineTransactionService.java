package com.sipl.mspvl.dao.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sipl.mspvl.request.OfflineTransactionRequest;
import com.sipl.mspvl.response.ApiResponseDTO;

@Service
public interface OfflineTransactionService {

	public ApiResponseDTO<?> addOfflineGradingTransactions(List<OfflineTransactionRequest> offlineTransactionRequest);
}
