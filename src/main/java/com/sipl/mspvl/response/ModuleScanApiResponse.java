package com.sipl.mspvl.response;

import java.util.Optional;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ModuleScanApiResponse {
    private ModuleScanResponse moduleScanResponse;
    private HttpStatus status;
    private String message;
    private boolean error;
}
