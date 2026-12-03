package org.pshenko.springboot.service;

import org.pshenko.springboot.exception.user.UserAlreadyExistsException;
import org.pshenko.springboot.exception.user.UserNotFoundException;
import org.pshenko.springboot.mapper.UserMapper;
import org.pshenko.springboot.model.User;
import org.pshenko.springboot.repository.UserRepository;
import org.pshenko.springboot.web.dto.user.CreateUserRequest;
import org.pshenko.springboot.web.dto.user.UpdateUserRequest;
import org.pshenko.springboot.web.dto.user.UserResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserMapper userMapper;
    private final PetService petService;
    private final UserRepository userRepository;
    private Long idCounter;

    public UserService(UserMapper userMapper, UserRepository userRepository, PetService petService) {
        this.userMapper = userMapper;
        this.userRepository = userRepository;
        this.petService = petService;
        this.idCounter = 0L;
    }

    public UserResponse create(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new UserAlreadyExistsException("Пользователь с почтой %s уже существует".formatted(request.email()));
        }
        User user = userMapper.toUser(++idCounter, request);
        return userMapper.toResponse(userRepository.save(user));
    }

    public UserResponse getById(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException("Пользователь с id=%d не найден".formatted(id)));
        return userMapper.toResponse(user);
    }

    public UserResponse update(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException("Пользователь с id=%d не найден".formatted(id)));
        User updated = userMapper.updateUser(user, request);
        return userMapper.toResponse(userRepository.save(updated));
    }

    public void delete(Long id) {
        userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException("Пользователь с id=%d не найден".formatted(id)));
        petService.deleteAllByUserId(id);
        userRepository.deleteById(id);
    }

    public List<UserResponse> getAll() {
        return userRepository.findAll()
            .stream()
            .map(userMapper::toResponse)
            .toList();
    }
}
