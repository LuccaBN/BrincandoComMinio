package com.carbigdata.backend.dto.auth;

public record LoginResponse(
        String token,
        String type,
        Long expiresIn
) {
}