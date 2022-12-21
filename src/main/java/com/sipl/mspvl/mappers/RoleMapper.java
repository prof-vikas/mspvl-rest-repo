package com.sipl.mspvl.mappers;

import java.util.List;

import org.mapstruct.Mapper;

import com.sipl.mspvl.dao.entities.Role;
import com.sipl.mspvl.dtos.RoleDto;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    List<RoleDto> mapRoleToRoleDtos(List<Role> users);

    RoleDto mapRoleToRoleDto(Role role);
}
