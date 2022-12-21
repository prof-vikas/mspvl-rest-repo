package com.sipl.mspvl.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SunSimulatorSummaryDto {
    private Integer transactionCount;
    private boolean status;
}
