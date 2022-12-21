package com.sipl.mspvl.response;

import java.util.List;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.TransactionDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TransactionApiResponse {
	private TransactionDto transactionDto;
	private List<TransactionDto> transactionDtos;
	private HttpStatus status;
	private String message;
	private boolean error;
}
