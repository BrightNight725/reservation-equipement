package com.reservation.auth.login;

import com.reservation.auth.jwt.JwtService;
import com.reservation.auth.user.User;
import com.reservation.auth.user.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Vérifie l'e-mail et le mot de passe, puis donne un badge JWT (F1).
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String dummyHash;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        // Hash factice : sert a prendre le meme temps quand l'email n'existe pas
        this.dummyHash = passwordEncoder.encode("mot-de-passe-factice");
    }

    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        // Requete parametree generee par Spring Data JPA : pas d'injection SQL possible
        Optional<User> userOpt = userRepository.findByEmail(email);

        // E-mail inconnu : on calcule quand même un hash, pour répondre aussi lentement
        // que pour un e-mail connu. Sinon, le temps de réponse révélerait quels comptes existent.
        if (userOpt.isEmpty()) {
            passwordEncoder.matches(request.password(), dummyHash);
            throw new BadCredentialsException("Identifiants invalides");
        }

        User user = userOpt.get();
        // On ne "déchiffre" jamais un hash : BCrypt hache le mot de passe tapé et compare les deux
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Identifiants invalides");
        }

        // Tout est bon : on fabrique le badge
        String token = jwtService.generateToken(user);
        return new LoginResponse(token, "Bearer",
                jwtService.getExpirationMs() / 1000, user.getRole().name());
    }
}