package com.sipl.mspvl.mappers;

import com.sipl.mspvl.dao.entities.Role;
import com.sipl.mspvl.dao.entities.User;
import com.sipl.mspvl.dtos.UserDto;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2023-07-18T10:35:58+0530",
    comments = "version: 1.3.0.Beta2, compiler: javac, environment: Java 1.8.0_202 (Oracle Corporation)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public User mapUserDtoToUser(UserDto userDto) {
        if ( userDto == null ) {
            return null;
        }

        User user = new User();

        user.setRole( userDtoToRole( userDto ) );
        user.setId( userDto.getId() );
        user.setName( userDto.getName() );
        user.setUserId( userDto.getUserId() );
        user.setPassword( userDto.getPassword() );

        return user;
    }

    @Override
    public List<UserDto> mapUsersToUserDtos(List<User> users) {
        if ( users == null ) {
            return null;
        }

        List<UserDto> list = new ArrayList<UserDto>( users.size() );
        for ( User user : users ) {
            list.add( mapUserToUserDto( user ) );
        }

        return list;
    }

    @Override
    public UserDto mapUserToUserDto(User user) {
        if ( user == null ) {
            return null;
        }

        UserDto userDto = new UserDto();

        String name = userRoleName( user );
        if ( name != null ) {
            userDto.setRoleName( name );
        }
        Integer id = userRoleId( user );
        if ( id != null ) {
            userDto.setRoleId( String.valueOf( id ) );
        }
        userDto.setId( user.getId() );
        userDto.setName( user.getName() );
        userDto.setUserId( user.getUserId() );
        userDto.setPassword( user.getPassword() );

        return userDto;
    }

    protected Role userDtoToRole(UserDto userDto) {
        if ( userDto == null ) {
            return null;
        }

        Role role = new Role();

        if ( userDto.getRoleId() != null ) {
            role.setId( Integer.parseInt( userDto.getRoleId() ) );
        }

        return role;
    }

    private String userRoleName(User user) {
        if ( user == null ) {
            return null;
        }
        Role role = user.getRole();
        if ( role == null ) {
            return null;
        }
        String name = role.getName();
        if ( name == null ) {
            return null;
        }
        return name;
    }

    private Integer userRoleId(User user) {
        if ( user == null ) {
            return null;
        }
        Role role = user.getRole();
        if ( role == null ) {
            return null;
        }
        Integer id = role.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
