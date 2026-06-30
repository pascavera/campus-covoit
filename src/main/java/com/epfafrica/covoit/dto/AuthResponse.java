package com.epfafrica.covoit.dto;

public record AuthResponse(
        String token,
        String type,
        Long userId,
        String username,
        String role
) {
    public AuthResponse(String token, Long userId, String username, String role) {
        this(token, "Bearer", userId, username, role);
    }
}
