package com.sipl.mspvl.dtos;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class DeviceDto implements Serializable {
	private static final long serialVersionUID = 1L;
	private String deviceNameAndroid;
	private String deviceName;
	private Boolean isApproved;
	private Boolean isActive;

}
