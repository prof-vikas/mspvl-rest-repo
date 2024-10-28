package com.sipl.mspvl.dao.service.sp.response;

import java.io.Serializable;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.RfidStatusModuleStatusDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RfidStatusApiResponse implements Serializable{
	private static final long serialVersionUID = 1L;

    private RfidStatusModuleStatusDto rfidStatusModuleStatusDto;
    private HttpStatus status;
    private String message;
    private boolean error;
}
