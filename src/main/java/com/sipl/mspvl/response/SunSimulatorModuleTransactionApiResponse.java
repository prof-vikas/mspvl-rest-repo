package com.sipl.mspvl.response;

import java.io.Serializable;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.models.SunSimulatorModuleTransaction;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class SunSimulatorModuleTransactionApiResponse implements Serializable{
	private static final long serialVersionUID = 1L;
    private SunSimulatorModuleTransaction sunSimulatorModuleTransaction;
    private HttpStatus status;
    private String message;
    private boolean error;
}
