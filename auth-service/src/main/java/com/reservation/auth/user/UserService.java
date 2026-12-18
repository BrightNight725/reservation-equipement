package com.reservation.auth.user;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.List;

/** F7 : creation et liste des comptes clubs. */
@Service
public class UserService {

    private static final int BCRYPT_MAX_OCTETS = 72;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse createClub(CreateUserRequest request) {
        // bcrypt compte en octets, et une lettre accentuee en prend 2
        if (request.password().getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_OCTETS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le mot de passe est trop long");
        }

        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw emailDejaPris();
        }

        // S1 : on enregistre le hash, jamais le mot de passe
        String hash = passwordEncoder.encode(request.password());
        // Le role est impose ici : impossible de se fabriquer un compte ADMIN par cette route
        User user = new User(email, hash, Role.CLUB, request.clubName().trim());
        try {
            return UserResponse.from(userRepository.save(user));
        } catch (DataIntegrityViolationException e) {
            // Deux creations au meme instant : la base refuse le doublon
            throw emailDejaPris();
        }
    }

    public List<UserResponse> listClubs() {
        return userRepository.findByRoleOrderByClubNameAsc(Role.CLUB).stream()
                .map(UserResponse::from)
                .toList();
    }

    private static ResponseStatusException emailDejaPris() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Un compte existe déjà avec cette adresse e-mail");
    }
}
