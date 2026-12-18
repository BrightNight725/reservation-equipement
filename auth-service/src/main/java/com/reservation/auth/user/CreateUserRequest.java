package com.reservation.auth.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Ce que l'admin envoie pour creer un compte club (F7). Les regles sont verifiees cote serveur (S5). */
public record CreateUserRequest(
        @NotBlank(message = "L'adresse e-mail est obligatoire")
        @Email(message = "L'adresse e-mail n'est pas valide")
        @Size(max = 255, message = "L'adresse e-mail est trop longue")
        String email,

        // 12 caracteres minimum ; 72 maximum car bcrypt ne sait pas hacher plus long
        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 12, max = 72, message = "Le mot de passe doit contenir entre 12 et 72 caractères")
        String password,

        @NotBlank(message = "Le nom du club est obligatoire")
        @Size(max = 100, message = "Le nom du club est trop long")
        String clubName
) {}
