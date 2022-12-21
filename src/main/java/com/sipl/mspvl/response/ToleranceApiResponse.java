package com.sipl.mspvl.response;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.ToleranceDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ToleranceApiResponse {
    private ToleranceDto toleranceDto;
    private HttpStatus status;
    private String message;
    private boolean error;
}
