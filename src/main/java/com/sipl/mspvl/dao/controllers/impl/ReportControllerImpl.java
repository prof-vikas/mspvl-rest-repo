package com.sipl.mspvl.dao.controllers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.controllers.ReportController;
import com.sipl.mspvl.dao.service.ReportService;
import com.sipl.mspvl.request.ReportRequest;
import com.sipl.mspvl.response.TransactionApiResponse;

@Service
public class ReportControllerImpl implements ReportController {

    @Autowired
    private ReportService service;

    @Override
    public ResponseEntity<TransactionApiResponse> getSpecifiedTransactions(ReportRequest dashBoardDataRequest) {
	return service.getSpecifiedTransactions(dashBoardDataRequest);
    }
}
