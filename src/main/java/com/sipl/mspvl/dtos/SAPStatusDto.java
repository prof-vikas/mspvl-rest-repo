package com.sipl.mspvl.dtos;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SAPStatusDto {
	private Integer id;
	private Boolean sapStatus;
	private String modifiedBy;
	private LocalDateTime modifiedTime;

}
