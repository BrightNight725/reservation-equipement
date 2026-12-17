package com.reservation.auth.user;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

/**
 * Accès à la table users. On écrit seulement le NOM de la méthode, Spring Data écrit le SQL :
 *   findByEmail(x)  ->  SELECT * FROM users WHERE email = ?
 * Le "?" est une requête préparée : pas d'injection SQL possible (S5).
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRoleOrderByClubNameAsc(Role role);
}