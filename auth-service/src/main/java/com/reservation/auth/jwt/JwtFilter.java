package com.reservation.auth.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Lit le badge JWT avant chaque requete et dit a Spring Security qui est connecte.
 * Badge absent, faux ou expire : personne n'est connecte, et SecurityConfig repond 401.
 */
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        // Le badge arrive dans l'en-tête HTTP   Authorization: Bearer <badge>
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                // substring(7) enlève le mot "Bearer " ; readToken vérifie la signature et la date
                Claims claims = jwtService.readToken(header.substring(7));
                // Spring Security attend le préfixe ROLE_ : hasRole("ADMIN") cherche "ROLE_ADMIN"
                var role = new SimpleGrantedAuthority("ROLE_" + claims.get("role", String.class));
                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(claims.getSubject(), null, List.of(role)));
            } catch (JwtException | IllegalArgumentException e) {
                SecurityContextHolder.clearContext();
            }
        }
        // Dans tous les cas on passe à la suite : c'est SecurityConfig qui autorise ou refuse
        chain.doFilter(request, response);
    }
}
