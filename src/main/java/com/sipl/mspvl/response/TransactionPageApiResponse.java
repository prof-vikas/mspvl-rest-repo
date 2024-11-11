package com.sipl.mspvl.response;

import java.io.Serializable;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.TransactionDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TransactionPageApiResponse implements Serializable{
	private static final long serialVersionUID = 1L;
	private Page<TransactionDto> transactionDto;
	private HttpStatus status;
	private String message;
	private boolean error;
}
