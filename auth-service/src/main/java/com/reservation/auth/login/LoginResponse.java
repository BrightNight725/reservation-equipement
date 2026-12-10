package com.reservation.auth.login;

public record LoginResponse(
        String token,
        String tokenType,
        long expiresIn,
        String role
) {}