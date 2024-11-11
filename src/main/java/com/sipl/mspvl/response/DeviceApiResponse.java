package com.sipl.mspvl.response;

import java.io.Serializable;
import java.util.List;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.DeviceDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class DeviceApiResponse   implements Serializable{
	private static final long serialVersionUID = 1L;
	private DeviceDto deviceDto;
	private List<DeviceDto> deviceDtos;
	private HttpStatus status;
	private String message;
	private boolean error;
}
