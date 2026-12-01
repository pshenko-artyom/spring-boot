package org.pshenko.springboot.web.dto.pet;

public record PetResponse(
    Long id,
    String name,
    Long userId
) {
}
