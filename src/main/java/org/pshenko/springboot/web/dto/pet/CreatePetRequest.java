package org.pshenko.springboot.web.dto.pet;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreatePetRequest(
    @NotBlank(message = "Имя питомца не может быть пустым")
    String name,
    @NotNull(message = "Идентификатор пользователя является обязательным")
    @Positive(message = "Идентификатор пользователя должен быть положительным")
    Long userId
) {
}
