package org.pshenko.springboot.web.dto.pet;

import jakarta.validation.constraints.NotBlank;

public record UpdatePetRequest(
    @NotBlank(message = "Имя питомца не может быть пустым")
    String name
) {
}
