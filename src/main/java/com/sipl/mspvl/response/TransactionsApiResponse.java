package com.sipl.mspvl.response;

import java.io.Serializable;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.TransactionDto;
import com.sipl.mspvl.dtos.TransactionReportMetadataDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TransactionsApiResponse implements Serializable{
	private static final long serialVersionUID = 1L;
	private Page<TransactionReportMetadataDto> transactionDto;
	private List<TransactionDto> transactionDtos;
	private String filePath;
	private HttpStatus status;
	private String message;
	private boolean error;
}
