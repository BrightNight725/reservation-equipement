package com.reservation.auth.login;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Le JSON attendu pour se connecter : {"email": "...", "password": "..."}.
 * "record" = petite classe Java qui contient seulement des données.
 * @NotBlank : pas vide ; @Email : forme d'un e-mail ; @Size : longueur maximum (S5).
 */
public record LoginRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 128) String password
) {}