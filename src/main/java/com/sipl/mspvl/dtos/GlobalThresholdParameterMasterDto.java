package com.sipl.mspvl.dtos;

import java.time.LocalDateTime;

import lombok.Data;
@Data
public class GlobalThresholdParameterMasterDto {
	private Integer Id;
	private String key;
	private Float value;
	private Integer tolerance;
	private String toleranceUnit;
	private Boolean isEnabled;
	private String createdBy;
	private LocalDateTime createdTime;
	private String modifiedBy;
	private LocalDateTime modifiedTime;
	private Boolean isActive;
}