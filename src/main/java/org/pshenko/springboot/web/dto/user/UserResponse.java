package org.pshenko.springboot.web.dto.user;

import org.pshenko.springboot.model.Pet;
import org.pshenko.springboot.web.dto.pet.PetResponse;

import java.util.List;

public record UserResponse(
    Long id,
    String name,
    String email,
    Integer age,
    List<PetResponse> pets
) {
}
