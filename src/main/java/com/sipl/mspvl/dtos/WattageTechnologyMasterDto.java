package com.sipl.mspvl.dtos;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class WattageTechnologyMasterDto {
    private Integer wattageId;
    private Integer wattage;
    private String technology;
    private String createdBy;
    private LocalDateTime createdTime;
}
