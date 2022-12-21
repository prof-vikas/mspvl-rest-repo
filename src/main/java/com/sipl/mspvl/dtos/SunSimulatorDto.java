package com.sipl.mspvl.dtos;

import lombok.Data;

@Data
public class SunSimulatorDto {
    private Integer id;
    private String name;
    private String serverName;
    private boolean isSunSimulatorOnline;
}
