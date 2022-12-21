package com.sipl.mspvl.dtos;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ToleranceDto {
    private Integer id;
    private Float tolerance;
    private Boolean isActive;
    private String createdBy;
    private LocalDateTime createdTime;
    private String modifiedBy;
    private LocalDateTime modifiedTime;
}
