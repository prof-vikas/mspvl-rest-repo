package com.sipl.mspvl.response;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.ThresholdParameterDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ThresholdApiResponse {
    private ThresholdParameterDto thresholdParameterDto;
//	private ThresholdParameter thresholdParameter;
    private HttpStatus status;
    private String message;
    private boolean error;
}
