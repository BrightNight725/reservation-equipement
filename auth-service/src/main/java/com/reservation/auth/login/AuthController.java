package com.reservation.auth.login;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * Reçoit les demandes de connexion.
 * Un contrôleur est l'accueil du service : il reçoit la requête HTTP et passe le travail à AuthService.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // POST /api/auth/login (F1)
    // @RequestBody : transforme le JSON reçu en objet Java ; @Valid : vérifie les règles de LoginRequest
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}