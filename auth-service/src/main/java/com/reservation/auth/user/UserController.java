package com.reservation.auth.user;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

/** F7 : comptes clubs. L'acces est reserve a l'ADMIN dans SecurityConfig. */
@RestController
@RequestMapping("/api/auth/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // POST /api/auth/users : crée un compte, répond 201 (créé)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody CreateUserRequest request) {
        return userService.createClub(request);
    }

    // GET /api/auth/users : liste les comptes clubs, répond 200
    @GetMapping
    public List<UserResponse> list() {
        return userService.listClubs();
    }

    /** 400 : on explique quel champ est mal rempli. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> invalidField(MethodArgumentNotValidException e) {
        return ResponseEntity.badRequest()
                .body(Map.of("error", e.getFieldErrors().getFirst().getDefaultMessage()));
    }

    /** 409 (e-mail deja pris) ou 400 (mot de passe trop long). */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> refused(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("error", e.getReason()));
    }
}
