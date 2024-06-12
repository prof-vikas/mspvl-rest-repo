package com.sipl.mspvl.response;

import java.util.List;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.DeviceDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class DeviceApiResponse {
	private DeviceDto deviceDto;
	private List<DeviceDto> deviceDtos;
	private HttpStatus status;
	private String message;
	private boolean error;
}
