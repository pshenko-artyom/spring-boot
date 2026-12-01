package org.pshenko.springboot.web.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record UpdateUserRequest(
    @NotBlank(message = "Имя не может быть пустым")
    String name,

    @Email
    @NotBlank(message = "Почта не может быть пустой")
    String email,
    
    @NotNull
    @PositiveOrZero(message = "Возраст не может быть отрицательным")
    Integer age
) {
}
