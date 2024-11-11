package com.sipl.mspvl.response;

import java.io.Serializable;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.ToleranceDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ToleranceApiResponse implements Serializable{
	private static final long serialVersionUID = 1L;
    private ToleranceDto toleranceDto;
    private HttpStatus status;
    private String message;
    private boolean error;
}
