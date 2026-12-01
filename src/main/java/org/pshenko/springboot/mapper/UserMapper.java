package org.pshenko.springboot.mapper;

import org.pshenko.springboot.model.User;
import org.pshenko.springboot.web.dto.user.CreateUserRequest;
import org.pshenko.springboot.web.dto.user.UpdateUserRequest;
import org.pshenko.springboot.web.dto.user.UserResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class UserMapper {

    private final PetMapper petMapper;

    public UserMapper(PetMapper petMapper) {
        this.petMapper = petMapper;
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(
            user.id(),
            user.name(),
            user.email(),
            user.age(),
            user.pets()
                .stream()
                .map(petMapper::toResponse)
                .toList()
        );
    }

    public User toUser(Long userId, CreateUserRequest request) {
        return new User(
            userId,
            request.name(),
            request.email(),
            request.age(),
            new ArrayList<>()
        );
    }

    public User updateUser(User existing, UpdateUserRequest request) {
        return new User(
            existing.id(),
            request.name(),
            request.email(),
            request.age(),
            existing.pets()
        );
    }
}
