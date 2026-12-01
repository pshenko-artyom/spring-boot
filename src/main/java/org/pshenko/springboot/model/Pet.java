package org.pshenko.springboot.model;

public record Pet(
    Long id,
    String name,
    Long userId
) {
}
