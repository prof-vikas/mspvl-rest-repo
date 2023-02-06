package com.sipl.mspvl.facade.controllers;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.request.GradingSubmitRequest;
import com.sipl.mspvl.request.ModuleScanRequest;
import com.sipl.mspvl.response.GradingSubmitApiResponse;
import com.sipl.mspvl.response.ModuleScanApiResponse;
import com.sipl.mspvl.response.TransactionApiResponse;
import com.sipl.mspvl.response.TransactionForBarcodeScanPageApiResponse;
import com.sipl.mspvl.response.TransactionPageApiResponse;

@RestController
@RequestMapping("/facade")
@CrossOrigin(origins = "*")
public interface GradingUiFacadeController {
	@GetMapping("/{count}/{lineId}")
	ResponseEntity<TransactionForBarcodeScanPageApiResponse> getLatestTransactionsForBarcodeScanPage(
			@PathVariable int count, @PathVariable int lineId);

	@PostMapping("/scan")
	ResponseEntity<ModuleScanApiResponse> scanModuleSerialNumber(@RequestBody ModuleScanRequest moduleScanRequest);

	@GetMapping("/{barcode}")
	ResponseEntity<TransactionApiResponse> getLatestRejectedTransactions(@PathVariable String barcode);

	@PutMapping("/update")
	ResponseEntity<GradingSubmitApiResponse> updateRejectedTransaction(
			@RequestBody GradingSubmitRequest gradingSubmitRequest);

	@PatchMapping("/submit")
	ResponseEntity<GradingSubmitApiResponse> submitGradingInput(@RequestBody GradingSubmitRequest gradingSubmitRequest);

	@GetMapping("/getLatestTransaction/{barcode}")
	ResponseEntity<TransactionApiResponse> getLatestTransactionBasedOnBarcodeNo(
			@PathVariable String barcode);
	
	@GetMapping("/getAllTransactionRecords/{barcode}")
	ResponseEntity<TransactionPageApiResponse> getAllPerviousTransactionBasedOnBarcodeNo(
			@RequestParam String barcode,@RequestParam Optional<Integer> pageNum,@RequestParam Optional<Integer> pageSize);
}
