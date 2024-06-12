package com.sipl.mspvl.dtos;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class DeviceDto {
	private String deviceNameAndroid;
	private LocalDateTime lastLoginTime;
	private Boolean isApproved;
}
