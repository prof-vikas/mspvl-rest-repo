package com.sipl.mspvl.response;

import java.io.Serializable;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.TransactionReportMetadataDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data

public class TransactionReportApiResponse implements Serializable{
	private static final long serialVersionUID = 1L;
	private Page<TransactionReportMetadataDto> preELTransactionReportResponseDtoList;
	private TransactionReportMetadataDto preELTransactionReportResponseDto;
	private HttpStatus status;
	private String message;
	private boolean error;

}
