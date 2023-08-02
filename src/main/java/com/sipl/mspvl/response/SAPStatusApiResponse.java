package com.sipl.mspvl.response;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.SAPStatusDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SAPStatusApiResponse {
	private SAPStatusDto sapstatus;
	private HttpStatus status;
	private String message;
	private boolean error;
}
