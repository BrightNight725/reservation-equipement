package com.reservation.auth.config;

import com.reservation.auth.jwt.JwtFilter;
import com.reservation.auth.jwt.JwtService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Réglages de sécurité du service : qui a le droit d'appeler quelle route (S4)
 * et comment les mots de passe sont hachés (S1).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // bcrypt avec un "cout" de 12 : assez lent pour decourager les attaques
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    // La "chaîne de filtres" : les contrôles que passe chaque requête avant d'arriver au contrôleur
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService) throws Exception {
        http
            // API sans cookie de session (on utilise le JWT) : pas besoin de protection CSRF
            .csrf(csrf -> csrf.disable())
            // STATELESS = le service ne garde aucune session en mémoire : tout est dans le badge
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // On desactive les pages de connexion par defaut de Spring
            .httpBasic(b -> b.disable())
            .formLogin(f -> f.disable())
            .authorizeHttpRequests(auth -> auth
                // La connexion est ouverte à tous : on n'a pas encore de badge à ce moment-là
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                .requestMatchers("/error").permitAll()
                .requestMatchers("/api/auth/users").hasRole("ADMIN")   // F7 : comptes clubs
                .anyRequest().authenticated()   // tout le reste : connexion obligatoire
            )
            // Lit le badge JWT avant de verifier les droits
            .addFilterBefore(new JwtFilter(jwtService), UsernamePasswordAuthenticationFilter.class)
            // Pas connecte : 401. Connecte mais pas admin : 403.
            .exceptionHandling(e -> e.accessDeniedHandler((req, res, ex) -> {
                res.setStatus(403);
                res.setContentType("application/json;charset=UTF-8");
                res.getWriter().write("{\"error\":\"Accès réservé à l'administrateur\"}");
            }).authenticationEntryPoint((req, res, ex) -> {
                res.setStatus(401);
                res.setContentType("application/json");
                res.getWriter().write("{\"error\":\"Authentification requise\"}");
            }));
        return http.build();
    }
}