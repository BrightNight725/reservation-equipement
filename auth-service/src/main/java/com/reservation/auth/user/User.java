package com.reservation.auth.user;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Un compte utilisateur. @Entity : cette classe correspond à une table de la base.
 * Un objet User = une ligne de la table "users" ; un attribut = une colonne.
 */
@Entity
@Table(name = "users")
public class User {

    // Clé primaire : numéro unique, donné automatiquement par PostgreSQL
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // unique = true : la base refuse deux comptes avec le même e-mail
    @Column(nullable = false, unique = true, length = 255)
    private String email;

    // On ne stocke JAMAIS le mot de passe, seulement son hash bcrypt (etape 4B)
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    // On enregistre le mot "ADMIN" ou "CLUB", pas un numéro
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    // Vide (null) pour l'administrateur
    @Column(name = "club_name", length = 100)
    private String clubName;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // Constructeur vide obligatoire pour JPA
    protected User() {}

    public User(String email, String passwordHash, Role role, String clubName) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.clubName = clubName;
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public String getClubName() { return clubName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}