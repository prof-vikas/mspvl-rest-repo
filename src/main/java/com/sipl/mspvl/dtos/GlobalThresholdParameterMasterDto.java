package com.sipl.mspvl.dtos;

import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.Data;
@Data
public class GlobalThresholdParameterMasterDto  implements Serializable{
	private static final long serialVersionUID = 1L;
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