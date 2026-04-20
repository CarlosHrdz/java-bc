package com.carloshrdz.demo.security.api;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {
}
