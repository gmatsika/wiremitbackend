package com.gmatsika.auth.response;

import com.gmatsika.auth.model.User;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record AuthResponse(
        String token,
        String type,
        String userId,
        String email,
        String name,
        LocalDateTime expiresAt
) {
    public static AuthResponse from(User user, String token, LocalDateTime expiresAt) {
        return AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .userId(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .expiresAt(expiresAt)
                .build();
    }
}
