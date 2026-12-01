package org.pshenko.springboot.mapper;

import org.pshenko.springboot.model.Pet;
import org.pshenko.springboot.web.dto.pet.CreatePetRequest;
import org.pshenko.springboot.web.dto.pet.PetResponse;
import org.pshenko.springboot.web.dto.pet.UpdatePetRequest;
import org.springframework.stereotype.Component;

@Component
public class PetMapper {
    public PetResponse toResponse(Pet pet) {
        return new PetResponse(
            pet.id(),
            pet.name(),
            pet.userId()
        );
    }

    public Pet toPet(Long petId, CreatePetRequest request) {
        return new Pet(
            petId,
            request.name(),
            request.userId()
        );
    }

    public Pet updatePet(Pet existing, UpdatePetRequest request) {
        return new Pet(
            existing.id(),
            request.name(),
            existing.userId()
        );
    }
}
