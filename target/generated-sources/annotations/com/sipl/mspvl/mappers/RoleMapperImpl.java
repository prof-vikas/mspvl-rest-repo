package com.sipl.mspvl.mappers;

import com.sipl.mspvl.dao.entities.Role;
import com.sipl.mspvl.dtos.RoleDto;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2024-07-05T11:16:33+0530",
    comments = "version: 1.3.0.Beta2, compiler: javac, environment: Java 1.8.0_144 (Oracle Corporation)"
)
@Component
public class RoleMapperImpl implements RoleMapper {

    @Override
    public List<RoleDto> mapRoleToRoleDtos(List<Role> users) {
        if ( users == null ) {
            return null;
        }

        List<RoleDto> list = new ArrayList<RoleDto>( users.size() );
        for ( Role role : users ) {
            list.add( mapRoleToRoleDto( role ) );
        }

        return list;
    }

    @Override
    public RoleDto mapRoleToRoleDto(Role role) {
        if ( role == null ) {
            return null;
        }

        RoleDto roleDto = new RoleDto();

        roleDto.setId( role.getId() );
        roleDto.setName( role.getName() );
        roleDto.setDescription( role.getDescription() );
        roleDto.setModifiedBy( role.getModifiedBy() );
        roleDto.setCreatedBy( role.getCreatedBy() );

        return roleDto;
    }
}
