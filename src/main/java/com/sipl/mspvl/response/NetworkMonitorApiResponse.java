package com.sipl.mspvl.response;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class NetworkMonitorApiResponse {
	private String message;
	private HttpStatus status;
	private boolean error;
}
