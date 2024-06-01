package com.sipl.mspvl.dtos;

import java.io.Serializable;

import lombok.Data;

@Data
public class SunSimulatorDto implements Serializable{
	private static final long serialVersionUID = 1L;
    private Integer id;
    private String name;
    private String serverName;
    private boolean isSunSimulatorOnline;
}
