package com.sipl.mspvl.dtos;

import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ToleranceDto implements Serializable{
	private static final long serialVersionUID = 1L;  
	private Integer id;
    private Float tolerance;
    private Boolean isActive;
    private String createdBy;
    private LocalDateTime createdTime;
    private String modifiedBy;
    private LocalDateTime modifiedTime;
}
