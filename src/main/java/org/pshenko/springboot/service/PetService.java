package org.pshenko.springboot.service;

import org.pshenko.springboot.exception.pet.PetNotFoundException;
import org.pshenko.springboot.exception.user.UserNotFoundException;
import org.pshenko.springboot.mapper.PetMapper;
import org.pshenko.springboot.model.Pet;
import org.pshenko.springboot.model.User;
import org.pshenko.springboot.repository.PetRepository;
import org.pshenko.springboot.repository.UserRepository;
import org.pshenko.springboot.web.dto.pet.CreatePetRequest;
import org.pshenko.springboot.web.dto.pet.PetResponse;
import org.pshenko.springboot.web.dto.pet.UpdatePetRequest;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class PetService {
    private final PetRepository petRepository;
    private final UserRepository userRepository;
    private final PetMapper petMapper;
    private Long idCounter;

    public PetService(PetRepository petRepository, PetMapper petMapper, UserRepository userRepository) {
        this.petRepository = petRepository;
        this.petMapper = petMapper;
        this.userRepository = userRepository;
        this.idCounter = 0L;
    }

    public PetResponse create(CreatePetRequest request) {
        User owner = userRepository.findById(request.userId())
            .orElseThrow(() -> new UserNotFoundException("Пользователь с id=%d не найден".formatted(request.userId())));

        Pet pet = petMapper.toPet(++idCounter, request);
        Pet savedPet = petRepository.save(pet);

        owner.pets().add(savedPet);
        userRepository.save(owner);

        return petMapper.toResponse(savedPet);
    }

    public PetResponse getById(Long id) {
        Pet pet = petRepository.findById(id)
            .orElseThrow(() -> new PetNotFoundException("Питомец с id=%d не найден".formatted(id)));
        return petMapper.toResponse(pet);
    }

    public PetResponse update(Long id, UpdatePetRequest request
    ) {
        Pet pet = petRepository.findById(id)
            .orElseThrow(() -> new PetNotFoundException("Питомец с id=%d не найден".formatted(id)));
        User owner = userRepository.findById(pet.userId())
            .orElseThrow(() -> new UserNotFoundException("Пользователь с id=%d не найден".formatted(pet.userId())));

        Pet updated = petMapper.updatePet(pet, request);
        Pet savedPet = petRepository.save(updated);

        owner.pets().removeIf(p -> Objects.equals(p.id(), id));
        owner.pets().add(savedPet);
        userRepository.save(owner);

        return petMapper.toResponse(savedPet);
    }

    public void deleteById(Long id) {
        Pet pet = petRepository.findById(id)
            .orElseThrow(() -> new PetNotFoundException("Питомец с id=%d не найден".formatted(id)));
        User owner = userRepository.findById(pet.userId())
            .orElseThrow(() -> new UserNotFoundException("Пользователь с id=%d не найден".formatted(pet.userId())));

        owner.pets().removeIf(p -> Objects.equals(p.id(), id));
        userRepository.save(owner);

        petRepository.deleteById(id);
    }

    public void deleteAllByUserId(Long id) {
        petRepository.deleteAllByUserId(id);
    }
}
