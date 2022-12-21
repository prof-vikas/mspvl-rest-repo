package com.sipl.mspvl.response;

import java.util.Map;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TransactionSummaryApiResponse {
    private Map<String, Integer> transactionsSummaryMap;
    private HttpStatus status;
    private String message;
    private boolean error;
}
