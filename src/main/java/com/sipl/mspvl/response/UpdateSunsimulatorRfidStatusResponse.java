package com.sipl.mspvl.response;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UpdateSunsimulatorRfidStatusResponse {
    private Boolean isRfidUpdated;
    private HttpStatus status;
    private String message;
    private Boolean error;
}
