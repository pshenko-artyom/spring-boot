package org.pshenko.springboot.web.dto.error;

import java.time.LocalDateTime;

public record ServerMessageError(
    String message,
    String detailedMessage,
    LocalDateTime errorTime
) {
}
