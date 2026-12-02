package org.pshenko.springboot.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.pshenko.springboot.model.Pet;
import org.pshenko.springboot.web.dto.pet.CreatePetRequest;
import org.pshenko.springboot.web.dto.pet.PetResponse;
import org.pshenko.springboot.web.dto.pet.UpdatePetRequest;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PetMapper {

    PetResponse toResponse(Pet pet);

    @Mapping(target = "id", source = "petId")
    Pet toPet(Long petId, CreatePetRequest request);

    @Mapping(target = "id", source = "existing.id")
    @Mapping(target = "name", source = "request.name")
    @Mapping(target = "userId", source = "existing.userId")
    Pet updatePet(Pet existing, UpdatePetRequest request);
}
