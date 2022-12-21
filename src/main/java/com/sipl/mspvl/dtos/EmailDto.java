package com.sipl.mspvl.dtos;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class EmailDto {
	private Integer id;
	private String name;
	private String emailId;
	private Boolean active;
	private LocalDateTime creationTime;
	private String createdBy;
	private String modifiedBy;
	private LocalDateTime modifiedTime;
}
