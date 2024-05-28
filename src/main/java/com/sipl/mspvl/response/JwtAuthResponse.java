package com.sipl.mspvl.response;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class JwtAuthResponse {
	private String token;
	private com.sipl.mspvl.dtos.UserDto userDto;
	private String message;
	private HttpStatus status;
	private boolean error;

}
