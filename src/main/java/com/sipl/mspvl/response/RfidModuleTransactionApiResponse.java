package com.sipl.mspvl.response;

import java.io.Serializable;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.models.RfidModuleTransaction;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class RfidModuleTransactionApiResponse implements Serializable{
	private static final long serialVersionUID = 1L;
	private RfidModuleTransaction rfidModuleTransaction;
    private HttpStatus status;
    private String message;
    private Boolean error;
}
