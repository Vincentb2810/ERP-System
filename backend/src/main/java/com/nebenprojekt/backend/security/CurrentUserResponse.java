package com.nebenprojekt.backend.security;

import java.util.List;

public record CurrentUserResponse(Long id, String name, String email, String role, List<String> permissions) {
}
