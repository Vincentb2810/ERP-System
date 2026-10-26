package com.nebenprojekt.backend.security;

public record LoginRequest(String email, String password) {
}