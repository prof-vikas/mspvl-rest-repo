package com.sipl.mspvl.dtos;

import java.time.LocalDate;

import com.sipl.mspvl.dao.entities.User;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class DeviceDto {
	private String deviceNameAndroid;
	private LocalDate approvalDate;
	private Boolean isApproved;
	private Boolean isActive;
	private User user;
}
