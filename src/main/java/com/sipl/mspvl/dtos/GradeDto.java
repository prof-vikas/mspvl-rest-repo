package com.sipl.mspvl.dtos;

import lombok.Data;

@Data
public class GradeDto {
    private Integer id;
    private String name;
    private String description;
    private Boolean active;
}
