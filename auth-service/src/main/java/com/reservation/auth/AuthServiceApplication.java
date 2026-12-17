package com.reservation.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point de départ du service d'authentification (comptes, mots de passe, badges JWT).
 * @SpringBootApplication : Spring cherche tout seul les classes du projet et les démarre.
 */
@SpringBootApplication
public class AuthServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(AuthServiceApplication.class, args);
	}

}
