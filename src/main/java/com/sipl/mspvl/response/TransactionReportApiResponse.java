package com.sipl.mspvl.response;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.TransactionReportMetadataDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data

public class TransactionReportApiResponse {
	private Page<TransactionReportMetadataDto> preELTransactionReportResponseDtoList;
	private TransactionReportMetadataDto preELTransactionReportResponseDto;
	private HttpStatus status;
	private String message;
	private boolean error;

}
