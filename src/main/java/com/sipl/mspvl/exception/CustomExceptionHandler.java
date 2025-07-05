package com.sipl.mspvl.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import com.sipl.mspvl.response.ApiResponse;

import io.jsonwebtoken.ExpiredJwtException;
import lombok.extern.slf4j.Slf4j;

@ControllerAdvice
@Slf4j
public class CustomExceptionHandler {

	@ExceptionHandler(value = { ExpiredJwtException.class })
	public ResponseEntity<ApiResponse> handleExpiredJwtException(ExpiredJwtException ex, WebRequest request) {
		log.info("handleExpiredJwtException {} ",ex);
		ResponseEntity<ApiResponse> apiReponse = new ResponseEntity<ApiResponse>(
				new ApiResponse("Token Has Been Expired", HttpStatus.NOT_ACCEPTABLE, true), HttpStatus.NOT_ACCEPTABLE);
		return apiReponse;
	}

	@ExceptionHandler(value = { CustomRuntimeException.class })
	public ResponseEntity<ApiResponse> handleSessionExpired(CustomRuntimeException ex, WebRequest request) {
		log.info("handleSessionExpired {} ",ex);
		ResponseEntity<ApiResponse> apiReponse = new ResponseEntity<ApiResponse>(
				new ApiResponse("Due to inactivity your session has been expired please relogin",
						HttpStatus.REQUEST_TIMEOUT, true),
				HttpStatus.OK);
		return apiReponse;
	}

	@ExceptionHandler(value = { UserBlockedException.class })
	public ResponseEntity<ApiResponse> UserBlockedException(UserBlockedException ex, WebRequest request) {
		log.info("UserBlockedException {} ",ex);
		ResponseEntity<ApiResponse> apiReponse = new ResponseEntity<ApiResponse>(
				new ApiResponse("You are blocked, please contact the admin or try logging in after some time.",
						HttpStatus.REQUEST_TIMEOUT, true),
				HttpStatus.OK);
		return apiReponse;
	}

	@ExceptionHandler(value = { SessionExpireException.class })
	public ResponseEntity<ApiResponse> SessionException(SessionExpireException ex, WebRequest request) {
		log.info("SessionException {} ",ex);
		ResponseEntity<ApiResponse> apiReponse = new ResponseEntity<ApiResponse>(
				new ApiResponse("Your session has been expired.", HttpStatus.REQUEST_TIMEOUT, true), HttpStatus.OK);
		return apiReponse;
	}
	
	@ExceptionHandler(value = { DeviceNotApprovedException.class })
	public ResponseEntity<ApiResponse> DeviceNotApprovedException(DeviceNotApprovedException ex, WebRequest request) {
		log.info("DeviceNotApprovedException {} ",ex);
		ResponseEntity<ApiResponse> apiReponse = new ResponseEntity<ApiResponse>(
				new ApiResponse("Your device has been rejeted, please contact the admin.", HttpStatus.REQUEST_TIMEOUT, true), HttpStatus.OK);
		return apiReponse;
	}
	
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
		log.info("Invalid input: {}", ex.getMessage());
		Map<String, String> response = new HashMap<>();
		response.put("error", "Invalid request parameters.");
		return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
	}
	
	@ExceptionHandler(value = { Exception.class })
	public ResponseEntity<ApiResponse> uncaugthException(Exception ex, WebRequest request) {
		log.info("uncaugthException {} ",ex);
		ResponseEntity<ApiResponse> apiReponse = new ResponseEntity<ApiResponse>(
				new ApiResponse("Internal Server Error", HttpStatus.INTERNAL_SERVER_ERROR, true), HttpStatus.OK);
		return apiReponse;
	}
}
