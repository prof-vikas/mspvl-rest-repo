package com.sipl.mspvl.dao.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sipl.mspvl.request.ReportRequest;
import com.sipl.mspvl.response.TransactionApiResponse;

@RestController
@RequestMapping("/report")
@CrossOrigin(origins = "*")
public interface ReportController {
    @PostMapping("/toFrom")
    ResponseEntity<TransactionApiResponse> getSpecifiedTransactions(@RequestBody ReportRequest dashBoardDataRequest);
}
