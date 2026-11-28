package com.nebenprojekt.backend.security;

public record CurrentUserResponse(Long id, String name, String email, String role) {
}