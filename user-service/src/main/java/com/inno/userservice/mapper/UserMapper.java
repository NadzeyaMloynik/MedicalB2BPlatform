package com.inno.userservice.mapper;

import com.inno.userservice.dto.createdtos.UserCreateDto;
import com.inno.userservice.dto.outdtos.UserDto;
import com.inno.userservice.dto.updatedtos.UserUpdateDto;
import com.inno.userservice.model.User;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDto toDto(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "company", ignore = true)
    User toEntity(UserCreateDto dto);

    @Mapping(target = "id", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateUser(UserUpdateDto dto, @MappingTarget User user);

    List<UserDto> toDtoList(List<User> users);
}