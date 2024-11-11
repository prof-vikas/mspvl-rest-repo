package com.sipl.mspvl.response;

import java.io.Serializable;
import java.util.List;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.GlobalThresholdParameterMasterDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class GlobalThresholdParameterApiResponse implements Serializable{
	private static final long serialVersionUID = 1L;
	private List<GlobalThresholdParameterMasterDto> globalThresholdParameterMasterDtos;
	private GlobalThresholdParameterMasterDto globalThresholdParameterMasterDto;
	private HttpStatus status;
	private String message;
	private boolean error;
}
