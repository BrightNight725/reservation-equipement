package com.reservation.auth.jwt;

import com.reservation.auth.user.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * Fabrique et vérifie les badges JWT.
 * Un badge = 3 parties séparées par des points : en-tête . contenu . signature.
 * Le contenu est LISIBLE par tous (donc jamais de mot de passe dedans), mais la signature
 * empêche de le modifier : il faudrait connaître JWT_SECRET.
 */
@Service
public class JwtService {

    // La clé secrète, la même dans les 3 services
    private final SecretKey key;
    private final long expirationMs;

    // @Value lit la valeur dans application.properties, qui la prend dans le .env (S2)
    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-ms}") long expirationMs) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expirationMs = expirationMs;
    }

    // Crée le badge remis après une connexion réussie
    public String generateToken(User user) {
        Date now = new Date();
        return Jwts.builder()
                // sub = le numéro du compte
                .subject(String.valueOf(user.getId()))
                .claim("email", user.getEmail())
                .claim("role", user.getRole().name())
                .claim("club", user.getClubName()) // nom affiche sur le site et les reservations
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMs)) // 1 heure
                // La signature : c'est elle qui rend le badge infalsifiable
                .signWith(key)
                .compact();
    }

    /** Verifie la signature et la date d'expiration. Leve une JwtException si le badge n'est pas bon. */
    public Claims readToken(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public long getExpirationMs() {
        return expirationMs;
    }
}
