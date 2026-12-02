package org.pshenko.springboot.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.pshenko.springboot.model.User;
import org.pshenko.springboot.web.dto.user.CreateUserRequest;
import org.pshenko.springboot.web.dto.user.UpdateUserRequest;
import org.pshenko.springboot.web.dto.user.UserResponse;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    UserResponse toResponse(User user);

    @Mapping(target = "id", source = "userId")
    @Mapping(target = "pets", expression = "java(new ArrayList<>())")
    User toUser(Long userId, CreateUserRequest request);

    @Mapping(target = "id", source = "existing.id")
    @Mapping(target = "name", source = "request.name")
    @Mapping(target = "email", source = "request.email")
    @Mapping(target = "age", source = "request.age")
    @Mapping(target = "pets", source = "existing.pets")
    User updateUser(User existing, UpdateUserRequest request);
}
