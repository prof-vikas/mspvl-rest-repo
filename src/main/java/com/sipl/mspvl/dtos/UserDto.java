package com.sipl.mspvl.dtos;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class UserDto {
	private Integer id;
	private String name;
	private String userId;
	private String password;
	private String roleId;
	private String roleName;
	private int wrongPasswordAttempts;
    private boolean blocked;
    private LocalDateTime blockTime;
    private LocalDateTime unblockTime;
    private LocalDateTime lastLoginTime;
    private LocalDateTime lastLogoutTime;
	public String getIpAddress() {
		// TODO Auto-generated method stub
		return null;
	}

}
