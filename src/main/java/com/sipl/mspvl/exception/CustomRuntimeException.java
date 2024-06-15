package com.sipl.mspvl.exception;

import org.springframework.http.HttpStatus;

public class CustomRuntimeException extends RuntimeException {
	private static final long serialVersionUID = 578117990894202655L;
	private HttpStatus httpStatus;

    public CustomRuntimeException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

}


