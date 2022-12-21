package com.sipl.mspvl.response;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.models.SunSimulatorModuleTransaction;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class SunSimulatorModuleTransactionApiResponse {
    private SunSimulatorModuleTransaction sunSimulatorModuleTransaction;
    private HttpStatus status;
    private String message;
    private boolean error;
}
