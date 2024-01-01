package com.sipl.mspvl.dao.service.sp.response;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditReaderResponse {

	private Object data;
	private HttpStatus status;
	private String message;
	private boolean success;
}