package com.sipl.mspvl.dao.service.sp.response;

import java.util.Map;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TransactionSummaryApiResponse {
    private Map<String, String> transactionsSummaryMap;
    private HttpStatus status;
    private String message;
    private boolean error;
}
