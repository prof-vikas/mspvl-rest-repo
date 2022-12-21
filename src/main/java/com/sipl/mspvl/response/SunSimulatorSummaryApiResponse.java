package com.sipl.mspvl.response;

import java.util.Map;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.SunSimulatorSummaryDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class SunSimulatorSummaryApiResponse {
    private Map<String, SunSimulatorSummaryDto> sunSimulatorSummaryMap;
    private HttpStatus status;
    private String message;
    private boolean error;
}
