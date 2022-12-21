package com.sipl.mspvl.response;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class GradingSubmitApiResponse {
    private String moduleSerialNumber;
    private HttpStatus status;
    private String message;
    private boolean error;
}
