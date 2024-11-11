package com.sipl.mspvl.response;

import java.io.Serializable;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.SAPStatusDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SAPStatusApiResponse implements Serializable{
	private static final long serialVersionUID = 1L;
	private SAPStatusDto sapstatus;
	private HttpStatus status;
	private String message;
	private boolean error;
}
