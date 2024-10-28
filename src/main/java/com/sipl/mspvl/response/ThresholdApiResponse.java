package com.sipl.mspvl.response;

import java.io.Serializable;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.ThresholdParameterDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ThresholdApiResponse implements Serializable{
	private static final long serialVersionUID = 1L;
    private ThresholdParameterDto thresholdParameterDto;
//	private ThresholdParameter thresholdParameter;
    private HttpStatus status;
    private String message;
    private boolean error;
}
