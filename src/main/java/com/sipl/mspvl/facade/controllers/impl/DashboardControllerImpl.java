package com.sipl.mspvl.facade.controllers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.facade.controllers.DashboardController;
import com.sipl.mspvl.facade.service.DashboardService;
import com.sipl.mspvl.response.SunSimulatorSummaryApiResponse;
import com.sipl.mspvl.response.TransactionApiResponse;
import com.sipl.mspvl.response.TransactionSummaryApiResponse;

@Service
public class DashboardControllerImpl implements DashboardController {
	@Autowired
	private DashboardService dashboardService;

	@Override
	public ResponseEntity<TransactionApiResponse> getLatestTransactions(int count) {
		return dashboardService.getLatestTransactions(count);
	}

	@Override
	public ResponseEntity<SunSimulatorSummaryApiResponse> getSunSimualtorSummary(int hours) {
		return dashboardService.getSunSimulatorStatus(hours);
	}

	@Override
	public ResponseEntity<TransactionSummaryApiResponse> getTransactionSummaryForChart(int hours) {
		return dashboardService.getTransactionSummary(hours);
	}
}
