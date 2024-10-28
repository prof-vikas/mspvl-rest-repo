package com.sipl.mspvl.dtos;

import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SAPStatusDto  implements Serializable{
	private static final long serialVersionUID = 1L;
	private Integer id;
	private Boolean sapStatus;
	private String modifiedBy;
	private LocalDateTime modifiedTime;

}
