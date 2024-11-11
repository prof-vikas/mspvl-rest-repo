package com.sipl.mspvl.response;

import java.io.Serializable;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UpdateSunsimulatorRfidStatusResponse implements Serializable{
	private static final long serialVersionUID = 1L;
    private Boolean isRfidUpdated;
    private HttpStatus status;
    private String message;
    private Boolean error;
}
