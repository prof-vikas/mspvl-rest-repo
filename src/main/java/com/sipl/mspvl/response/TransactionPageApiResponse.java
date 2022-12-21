package com.sipl.mspvl.response;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.TransactionDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TransactionPageApiResponse {
	private Page<TransactionDto> transactionDto;
	private HttpStatus status;
	private String message;
	private boolean error;
}
