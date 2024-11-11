package com.sipl.mspvl.dtos;

import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class EmailDto  implements Serializable{
	private static final long serialVersionUID = 1L;
	private Integer id;
	private String name;
	private String emailId;
	private Boolean active;
	private LocalDateTime creationTime;
	private String createdBy;
	private String modifiedBy;
	private LocalDateTime modifiedTime;
}
