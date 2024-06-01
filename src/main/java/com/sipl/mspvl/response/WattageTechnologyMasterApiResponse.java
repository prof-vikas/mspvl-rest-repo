package com.sipl.mspvl.response;

import java.io.Serializable;
import java.util.List;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.WattageTechnologyMasterDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class WattageTechnologyMasterApiResponse implements Serializable{
	private static final long serialVersionUID = 1L;
    private List<WattageTechnologyMasterDto> wattageTechnologyMasterDtos;
    private WattageTechnologyMasterDto wattageTechnologyMasterDto;
    private HttpStatus status;
    private String message;
    private boolean error;
}
