package com.sipl.mspvl.exception;

import org.springframework.http.HttpStatus;


public class UserBlockedException extends RuntimeException {
	private static final long serialVersionUID = 578117990894202655L;
	private HttpStatus httpStatus;

    public UserBlockedException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}
