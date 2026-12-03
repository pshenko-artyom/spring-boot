package org.pshenko.springboot.web.handler;

import org.jspecify.annotations.Nullable;
import org.pshenko.springboot.exception.pet.PetNotFoundException;
import org.pshenko.springboot.exception.user.UserAlreadyExistsException;
import org.pshenko.springboot.exception.user.UserNotFoundException;
import org.pshenko.springboot.web.dto.error.ServerMessageError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ServerMessageError> handleUserAlreadyExistsException(UserAlreadyExistsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
            new ServerMessageError("Пользователь уже существует", ex.getMessage(), LocalDateTime.now())
        );
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ServerMessageError> handleUserNotFoundException(UserNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
            new ServerMessageError("Пользователь не найден", ex.getMessage(), LocalDateTime.now())
        );
    }

    @ExceptionHandler(PetNotFoundException.class)
    public ResponseEntity<ServerMessageError> handleUserNotFoundException(PetNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
            new ServerMessageError("Питомец не найден", ex.getMessage(), LocalDateTime.now())
        );
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
        MethodArgumentNotValidException ex,
        HttpHeaders headers,
        HttpStatusCode status,
        WebRequest request
    ) {
        String message = ex.getBindingResult().getFieldErrors()
            .stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .collect(Collectors.joining("; "));
        return ResponseEntity.status(status.value()).body(
            new ServerMessageError("Ошибка валидации", message, LocalDateTime.now())
        );
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleExceptionInternal(
        Exception ex,
        @Nullable Object body,
        HttpHeaders headers,
        HttpStatusCode statusCode,
        WebRequest request
    ) {
        return ResponseEntity.status(statusCode).body(
            new ServerMessageError("Некорректный запрос", ex.getMessage(), LocalDateTime.now())
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ServerMessageError> handleException(Exception ex) {
        log.error("Непредвиденная ошибка на сервере", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
            new ServerMessageError(
                "Внутренняя ошибка сервера", "Непредвиденная ошибка на сервере", LocalDateTime.now()
            )
        );
    }
}
