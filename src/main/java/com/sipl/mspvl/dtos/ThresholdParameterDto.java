package com.sipl.mspvl.dtos;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ThresholdParameterDto {
    private Integer id;
    private Float voc;
    private Float isc;
    private Float ff;
    private Float rshunt;
    private Float rseries;
    private Float moduleEfficiency;
    private Float modTemp;
    private Float ambientTemp;
    private Boolean vocLessThanThreshold;
    private Boolean iscLessThanThreshold;
    private Boolean ffLessThanThreshold;
    private Boolean rshuntLessThanThreshold;
    private Boolean rseriesLessThanThreshold;
    private Boolean modEffLessThanThreshold;
    private Boolean modTempLessThanThreshold;
    private Boolean ambientTempLessThanThreshold;
    private Boolean isActive;
    private LocalDateTime modifiedTime;
    private String modifiedBy;
    private LocalDateTime createdTime;
    private String createdBy;
}
