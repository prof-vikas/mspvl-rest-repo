package com.sipl.mspvl.response;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.models.RfidModuleTransaction;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class RfidModuleTransactionApiResponse {
	private RfidModuleTransaction rfidModuleTransaction;
    private HttpStatus status;
    private String message;
    private Boolean error;
}
