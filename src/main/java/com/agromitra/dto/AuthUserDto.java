package com.agromitra.dto;

public record AuthUserDto(
        Long id,
        String username,
        String fullName,
        String role
) {
}
