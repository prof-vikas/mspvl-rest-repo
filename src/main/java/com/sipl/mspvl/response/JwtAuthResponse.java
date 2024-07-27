package com.sipl.mspvl.response;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.UserDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class JwtAuthResponse   {
	private String token;
	private UserDto userDto;
	private String message;
	private HttpStatus status;
	private boolean error;

}
