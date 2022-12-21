package com.sipl.mspvl.dtos;

import lombok.Data;

@Data
public class UserDto {
    private Integer id;
    private String name;
    private String userId;
    private String password;
    private String roleId;
    private String roleName;
}
