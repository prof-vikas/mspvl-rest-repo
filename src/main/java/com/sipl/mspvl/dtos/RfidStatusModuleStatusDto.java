package com.sipl.mspvl.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RfidStatusModuleStatusDto {
	private Integer id;
	private Boolean rfidStatus;
}
