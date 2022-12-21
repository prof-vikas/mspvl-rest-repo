package com.sipl.mspvl.facade.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.response.SunSimulatorSummaryApiResponse;
import com.sipl.mspvl.response.TransactionApiResponse;
import com.sipl.mspvl.response.TransactionSummaryApiResponse;

@RestController
@RequestMapping("/dashboard")
@CrossOrigin(origins = "*")
public interface DashboardController {
	@GetMapping("/{count}")
	ResponseEntity<TransactionApiResponse> getLatestTransactions(@PathVariable int count);

	@GetMapping("/ss/{hours}")
	ResponseEntity<SunSimulatorSummaryApiResponse> getSunSimualtorSummary(@PathVariable int hours);

	@GetMapping("/chart/{hours}")
	ResponseEntity<TransactionSummaryApiResponse> getTransactionSummaryForChart(@PathVariable int hours);
}
