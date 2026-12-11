package com.cjuol.shortlink.auth;

public record AuthResponse(String token, String email, String role) {
}
