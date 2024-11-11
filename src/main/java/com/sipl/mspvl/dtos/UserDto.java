package com.sipl.mspvl.dtos;

import java.io.Serializable;

import lombok.Data;

@Data
public class UserDto implements Serializable {
	private static final long serialVersionUID = 1L;
	private Integer id;
	private String name;
	private String userId;
	private String password;
	private String roleId;
	private String roleName;
	private String deviceName;
}
