package com.reservation.auth.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Transforme les erreurs Java en réponses JSON propres : {"error": "message"}.
 * Ainsi le client ne voit jamais le détail technique d'une erreur.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Mauvais e-mail ou mauvais mot de passe -> 401.
    // Même message dans les deux cas : un pirate ne sait pas si l'e-mail existe.
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, String>> badCredentials() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Identifiants invalides"));
    }

    // JSON illisible ou champ mal rempli -> 400
    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<Map<String, String>> invalidData() {
        return ResponseEntity.badRequest()
                .body(Map.of("error", "Donnees invalides"));
    }
}