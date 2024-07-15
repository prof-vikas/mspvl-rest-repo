package com.sipl.mspvl.dtos;

import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class WattageTechnologyMasterDto implements Serializable{
	private static final long serialVersionUID = 1L;
    private Integer wattageId;
    private Integer wattage;
    private String technology;
    private String createdBy;
    private LocalDateTime createdTime;
}
