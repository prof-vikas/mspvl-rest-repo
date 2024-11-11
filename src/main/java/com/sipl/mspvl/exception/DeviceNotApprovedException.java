package com.sipl.mspvl.exception;

import org.springframework.http.HttpStatus;

public class DeviceNotApprovedException  extends RuntimeException {
	private static final long serialVersionUID = 578117990894202655L;
	private HttpStatus httpStatus;

    public DeviceNotApprovedException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}

