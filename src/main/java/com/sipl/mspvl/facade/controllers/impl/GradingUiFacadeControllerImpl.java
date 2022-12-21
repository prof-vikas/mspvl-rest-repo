package com.sipl.mspvl.facade.controllers.impl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.facade.controllers.GradingUiFacadeController;
import com.sipl.mspvl.facade.service.GradingUiFacadeService;
import com.sipl.mspvl.request.GradingSubmitRequest;
import com.sipl.mspvl.request.ModuleScanRequest;
import com.sipl.mspvl.response.GradingSubmitApiResponse;
import com.sipl.mspvl.response.ModuleScanApiResponse;
import com.sipl.mspvl.response.TransactionApiResponse;
import com.sipl.mspvl.response.TransactionForBarcodeScanPageApiResponse;
import com.sipl.mspvl.response.TransactionPageApiResponse;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class GradingUiFacadeControllerImpl implements GradingUiFacadeController {
	@Autowired
	private GradingUiFacadeService gradingUiFacadeService;

	@Override
	public ResponseEntity<TransactionForBarcodeScanPageApiResponse> getLatestTransactionsForBarcodeScanPage(int count,
			int lineId) {
		return new ResponseEntity<>(gradingUiFacadeService.getLatestTransactionsForBarcodeScanPage(count, lineId),
				HttpStatus.OK);
	}

	@Override
	public ResponseEntity<ModuleScanApiResponse> scanModuleSerialNumber(ModuleScanRequest moduleScanRequest) {
		return new ResponseEntity<>(gradingUiFacadeService.scanModuleSerialNumber(moduleScanRequest), HttpStatus.OK);
	}

	@Override
	public ResponseEntity<GradingSubmitApiResponse> submitGradingInput(GradingSubmitRequest gradingSubmitRequest) {
		return new ResponseEntity<>(gradingUiFacadeService.submitGradingInput(gradingSubmitRequest), HttpStatus.OK);
	}

	@Override
	public ResponseEntity<TransactionApiResponse> getLatestRejectedTransactions(String barcode) {
		return new ResponseEntity<>(gradingUiFacadeService.getLatestRejectedTransactions(barcode), HttpStatus.OK);
	}

	@Override
	public ResponseEntity<GradingSubmitApiResponse> updateRejectedTransaction(
			GradingSubmitRequest gradingSubmitRequest) {
		return new ResponseEntity<>(gradingUiFacadeService.updateRejectedTransaction(gradingSubmitRequest),
				HttpStatus.OK);
	}

	@Override
	public ResponseEntity<TransactionApiResponse> getLatestTransactionBasedOnBarcodeNo(String barcode) {
		log.info("<<start>>getLatestTransactionBasedOnBarcodeNo endpoint called <<start>>");
		ResponseEntity<TransactionApiResponse> responseEntity = new ResponseEntity<>(
				gradingUiFacadeService.getLatestTransactionBasedOnBarcodeNo(barcode), HttpStatus.OK);
		log.info("<<end>>getLatestTransactionBasedOnBarcodeNo endpoint called <<end>>");
		return responseEntity;
	}

	@Override
	public ResponseEntity<TransactionPageApiResponse> getAllPerviousTransactionBasedOnBarcodeNo(String barcode,Optional<Integer> pageNum,
			Optional<Integer> pageSize) {
		log.info("<<start>>getAllPerviousTransactionBasedOnBarcodeNo endpoint called <<start>>");
		ResponseEntity<TransactionPageApiResponse> responseEntity = new ResponseEntity<>(
				gradingUiFacadeService.getAllPerviousTransactionBasedOnBarcodeNo(barcode,pageNum,pageSize), HttpStatus.OK);
		log.info("<<end>>getAllPerviousTransactionBasedOnBarcodeNo endpoint called <<end>>");
		return responseEntity;
	}
}
