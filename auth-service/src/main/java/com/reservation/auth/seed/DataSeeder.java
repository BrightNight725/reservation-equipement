package com.reservation.auth.seed;

import com.reservation.auth.user.Role;
import com.reservation.auth.user.User;
import com.reservation.auth.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * T4 : crée les comptes de test au démarrage (1 admin et 2 clubs), s'ils n'existent pas déjà.
 * Les mots de passe viennent du .env (S2). Changer le .env ensuite ne change pas un compte déjà créé.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;
    private final String clubPassword;

    public DataSeeder(UserRepository userRepository,
                      PasswordEncoder passwordEncoder,
                      @Value("${seed.admin-email}") String adminEmail,
                      @Value("${seed.admin-password}") String adminPassword,
                      @Value("${seed.club-password}") String clubPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.clubPassword = clubPassword;
    }

    @Override
    // Spring lance run() automatiquement, une fois le service démarré
    public void run(String... args) {
        createIfAbsent(adminEmail, adminPassword, Role.ADMIN, null);
        createIfAbsent("club.basket@exemple.fr", clubPassword, Role.CLUB, "Club de basket");
        createIfAbsent("club.tennis@exemple.fr", clubPassword, Role.CLUB, "Club de tennis");
    }

        private void createIfAbsent(String email, String rawPassword, Role role, String clubName) {
        String normalized = email.trim().toLowerCase();

        if (userRepository.existsByEmail(normalized)) {
            log.info("Compte deja present : {}", normalized);
            return;
        }

        // Securite : on refuse de creer un compte avec un mot de passe vide ou trop faible
        if (rawPassword == null || rawPassword.isBlank()
                || rawPassword.length() < 12 || rawPassword.startsWith("a_remplacer")) {
            log.error("Compte NON cree : {} -> mot de passe absent ou trop faible dans le .env", normalized);
            return;
        }

        // S1 : seul le hash BCrypt est enregistré
        String hash = passwordEncoder.encode(rawPassword);
        userRepository.save(new User(normalized, hash, role, clubName));
        log.info("Compte cree : {} ({})", normalized, role);
    }
}