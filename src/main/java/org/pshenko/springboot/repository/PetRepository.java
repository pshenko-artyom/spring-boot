package org.pshenko.springboot.repository;

import org.pshenko.springboot.model.Pet;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Repository
public class PetRepository {
    private final Map<Long, Pet> pets;

    public PetRepository() {
        this.pets = new HashMap<>();
    }

    public Pet save(Pet pet) {
        pets.put(pet.id(), pet);
        return pet;
    }

    public Optional<Pet> findById(Long id) {
        return Optional.ofNullable(pets.get(id));
    }

    public void deleteAllByUserId(Long userId) {
        pets.values().removeIf(pet -> Objects.equals(pet.userId(), userId));
    }

    public void deleteById(Long id) {
        pets.remove(id);
    }

    public void clear() {
        pets.clear();
    }
}
