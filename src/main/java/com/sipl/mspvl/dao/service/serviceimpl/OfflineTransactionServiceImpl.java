package com.sipl.mspvl.dao.service.serviceimpl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.sipl.mspvl.dao.entities.AuditEntity;
import com.sipl.mspvl.dao.entities.ModuleLine;
import com.sipl.mspvl.dao.entities.OfflineTransaction;
import com.sipl.mspvl.dao.entities.OfflineTransactionInterface;
import com.sipl.mspvl.dao.repositories.ModuleLineRepository;
import com.sipl.mspvl.dao.repositories.OfflineTransactionInterfaceRepository;
import com.sipl.mspvl.dao.repositories.OfflineTransactionRepository;
import com.sipl.mspvl.dao.service.OfflineTransactionService;
import com.sipl.mspvl.enums.ErrorStatusCodes;
import com.sipl.mspvl.mappers.OfflineTransactionMapper;
import com.sipl.mspvl.request.OfflineTransactionRequest;
import com.sipl.mspvl.response.ApiResponseDTO;
import com.sipl.mspvl.utilites.IncomingMessageParser;
import com.sipl.mspvl.utilites.ValidationUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class OfflineTransactionServiceImpl implements OfflineTransactionService {

	private final ValidationUtils validationUtils;
	private final OfflineTransactionMapper offlineTransactionMapper;
	private final OfflineTransactionRepository offlineTransactionRepository;
//	private final ConversionUtil conversionUtil;
	private final IncomingMessageParser incomingMessageParser;

	@Autowired
	private ModuleLineRepository moduleLineRepository;
	
	@Autowired
	private OfflineTransactionInterfaceRepository offlineTransactionInterfaceRepository;
	@Override
	public ApiResponseDTO<?> addOfflineGradingTransactions(List<OfflineTransactionRequest> offlineTransactionRequest) {
		try {
			if(offlineTransactionRequest==null && offlineTransactionRequest.isEmpty()) {
				return new ApiResponseDTO(null, null, HttpStatus.BAD_REQUEST,
						"Getting null / empty response from Android", true, ErrorStatusCodes.NONE);
			}
			
				OfflineTransactionInterface offlineTransactionInterface = new OfflineTransactionInterface();
				offlineTransactionInterface
						.setRequestObject(incomingMessageParser.parseObjectToJsonString(offlineTransactionRequest));
				offlineTransactionInterface.setResponseTimestamp(LocalDateTime.now());
				offlineTransactionInterface.setDeviceNameFromAndroid(offlineTransactionRequest.get(0).getDeviceName());
				offlineTransactionInterfaceRepository.save(offlineTransactionInterface);
			validationUtils.validateDto(offlineTransactionRequest);
			LocalDateTime startTime = LocalDateTime.now();
			log.info("addOfflineGradingTransactions Enpoint Started at " + startTime);
			int expectedRecordCount = offlineTransactionRequest.size();
			if (insertTransaction(offlineTransactionRequest, expectedRecordCount)) {
				return new ApiResponseDTO(null, null, HttpStatus.CREATED, "Offline Transaction Saved Successfully",
						false, ErrorStatusCodes.NONE);
			} else {
				return new ApiResponseDTO(null, null, HttpStatus.NOT_MODIFIED,
						"Offline Transaction Not Saved Successfully", true, ErrorStatusCodes.UNKNOWN_ERROR);
			}

		} catch (Exception e) {
			log.error("An error occurred while processing offline grading transactions: " + e.getMessage());
			return new ApiResponseDTO(null, null, HttpStatus.INTERNAL_SERVER_ERROR,
					"An error occurred while processing the request", true, ErrorStatusCodes.UNKNOWN_ERROR);
		}
	}

	private boolean insertTransaction(List<OfflineTransactionRequest> offlineTransactionRequests,
			int expectedRecordCount) {
		try {
			List<OfflineTransaction> offlineTransactions = new ArrayList<>();

			for (OfflineTransactionRequest offlineTransactionRequest : offlineTransactionRequests) {
				// Check if the moduleLineId exists before proceeding
				Optional<ModuleLine> moduleLineOptional = moduleLineRepository
						.findById(offlineTransactionRequest.getModuleLineId());
				if (!moduleLineOptional.isPresent()) {
					log.info("ModuleLine with id " + offlineTransactionRequest.getModuleLineId() + " does not exist.");
					return false; // Or throw an exception if appropriate
				}

				OfflineTransaction offlineTransaction = offlineTransactionMapper
						.mapofflineTransactionRequestToOfflineTransaction(offlineTransactionRequest);
				ModuleLine moduleTransaction = moduleLineOptional.get(); // Retrieve the existing ModuleLine entity
				offlineTransaction.setModuleLine(moduleTransaction); // Set the existing ModuleLine
				offlineTransaction.setIsProcessed(false);
				offlineTransaction.setAuditEntity(setAuditableFiled(offlineTransactionRequest));
				offlineTransactions.add(offlineTransaction);
			}

			log.info("Getting Data from Android " + offlineTransactions);
			offlineTransactionRepository.saveAll(offlineTransactions); // Save all transactions
			return expectedRecordCount == offlineTransactions.size();
		} catch (Exception e) {
			log.error("An error occurred while inserting offline transactions: " + e.getMessage());
			return false;
		}

	}
//		try {
//
//			List<OfflineTransaction> offlineTransactions = new ArrayList<OfflineTransaction>();
//			for (OfflineTransactionRequest offlineTransactionRequest : offlineTransactionRequests) {
//				OfflineTransaction offlineTransaction = offlineTransactionMapper
//						.mapofflineTransactionRequestToOfflineTransaction(offlineTransactionRequest);
//				ModuleLine moduleTransaction = new ModuleLine();
//				moduleTransaction.setId(offlineTransactionRequest.getModuleLineId());
//				offlineTransaction.setModuleLine(moduleTransaction);
//				offlineTransaction.setIsProcessed(false);
//				offlineTransaction.setAuditEntity(setAuditableFiled(offlineTransactionRequest));
//				offlineTransactions.add(offlineTransaction);
//			}
//
//			log.info("Getting Data from Android " + offlineTransactions);
//			offlineTransactionRepository.saveAll(offlineTransactions);
//			return expectedRecordCount == offlineTransactions.size();
//		} catch (Exception e) {
//			log.error("An error occurred while inserting offline transactions: " + e.getMessage());
//			return false;
//		}
//	}

	private AuditEntity setAuditableFiled(OfflineTransactionRequest offlineTransactions) {
		AuditEntity auditEntity = new AuditEntity();
		auditEntity.setCreatedBy(offlineTransactions.getUserId());
		auditEntity.setCreatedTime(LocalDateTime.now());
		return auditEntity;
	}
}
