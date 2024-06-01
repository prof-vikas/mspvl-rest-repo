package com.sipl.mspvl.dtos;

import java.io.Serializable;

import lombok.Data;

@Data
public class ModuleLineDto implements Serializable{
	private static final long serialVersionUID = 1L;
    private Integer moduleLineId;
    private String moduleLineName;
}
