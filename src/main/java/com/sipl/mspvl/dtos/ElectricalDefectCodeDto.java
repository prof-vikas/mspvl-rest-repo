package com.sipl.mspvl.dtos;

import java.io.Serializable;

import lombok.Data;

@Data
public class ElectricalDefectCodeDto  implements Serializable{
	private static final long serialVersionUID = 1L;
    private Integer id;
    private String code;
    private String description;
}
