package com.sipl.mspvl.dtos;

import lombok.Data;

@Data
public class RoleDto {
    private Integer id;
    private String name;
    private String description;
    private String modifiedBy;
    private String createdBy;
}
