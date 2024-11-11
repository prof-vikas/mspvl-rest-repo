package com.sipl.mspvl.response;

import java.io.Serializable;
import java.util.List;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.TransactionDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TransactionApiResponse  implements Serializable{
	private static final long serialVersionUID = 1L;
	private TransactionDto transactionDto;
	private List<TransactionDto> transactionDtos;
	private HttpStatus status;
	private String message;
	private boolean error;
}
