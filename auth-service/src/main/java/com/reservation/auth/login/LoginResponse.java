package com.reservation.auth.login;

/**
 * Le JSON renvoyé après une connexion réussie : le badge, sa durée en secondes et le rôle.
 */
public record LoginResponse(
        String token,
        String tokenType,
        long expiresIn,
        String role
) {}