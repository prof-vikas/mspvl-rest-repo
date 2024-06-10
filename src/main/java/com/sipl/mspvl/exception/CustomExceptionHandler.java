package com.sipl.mspvl.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import com.sipl.mspvl.response.ApiResponse;

import io.jsonwebtoken.ExpiredJwtException;

@ControllerAdvice
public class CustomExceptionHandler {

    
	@ExceptionHandler(value = { ExpiredJwtException.class })
	public ResponseEntity<ApiResponse> handleExpiredJwtException(ExpiredJwtException ex, WebRequest request) {
		ResponseEntity<ApiResponse> apiReponse = new ResponseEntity<ApiResponse>(
				new ApiResponse("Due to inactivity your session has been expired ", HttpStatus.REQUEST_TIMEOUT, true),
				HttpStatus.REQUEST_TIMEOUT);
		return apiReponse;
	}
	
	@ExceptionHandler(value = { CustomRuntimeException.class })
	public ResponseEntity<ApiResponse> handleSessionExpired(CustomRuntimeException ex, WebRequest request) {
		ResponseEntity<ApiResponse> apiReponse = new ResponseEntity<ApiResponse>(
				new ApiResponse("Due to inactivity your session has been expired please relogin", HttpStatus.REQUEST_TIMEOUT, true),
				HttpStatus.REQUEST_TIMEOUT);
		return apiReponse;
	}
}

