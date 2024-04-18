package com.sipl.mspvl.mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import com.sipl.mspvl.dao.entities.Role;
import com.sipl.mspvl.dao.entities.User;
import com.sipl.mspvl.dtos.UserDto;

@Mapper(componentModel = "spring")
public interface UserMapper {
    static Role getRoleById(int id) {
	return new Role(id);
    }

    @Mappings({ @Mapping(target = "role.id", source = "roleId", qualifiedByName = "getRoleById") })
    User mapUserDtoToUser(UserDto userDto);

    List<UserDto> mapUsersToUserDtos(List<User> users);

    @Mappings({ @Mapping(target = "roleId", source = "role.id"), @Mapping(target = "roleName", source = "role.name") })
    UserDto mapUserToUserDto(User user);

	UserDto mapUserToUserDto(String sessionId);
}
