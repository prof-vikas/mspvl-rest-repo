package com.sipl.mspvl.dtos;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ThresholdMasterDto {
    private Integer Id;
    private String keyElement;
    private Float value;
    private Boolean isEnabled;
    private Boolean isDeleted;
    private String createdBy;
    private LocalDateTime createdTime;
    private String modifiedBy;
    private LocalDateTime modifiedTime;
    private Integer wattageId;
    // private Boolean isLessThanThreshold;
    private Integer wattage;
    private String technology;
    private Boolean isActive;
}
