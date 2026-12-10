package fr.reunisport.reservation;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

/**
 * Version "lecture seule" du JwtService de auth-service :
 * ce service ne FABRIQUE pas de jetons, il vérifie seulement leur signature
 * avec la même clé partagée JWT_SECRET (lue dans le .env, S2).
 */
@Service
public class JwtService {

    private final SecretKey cle;

    public JwtService(@Value("${jwt.secret}") String secret) {
        this.cle = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /** Vérifie signature + expiration. Lève une JwtException si le jeton n'est pas bon. */
    public UtilisateurConnecte lireJeton(String jeton) {
        Claims c = Jwts.parser().verifyWith(cle).build()
                .parseSignedClaims(jeton)
                .getPayload();
        return new UtilisateurConnecte(
                Long.parseLong(c.getSubject()),
                c.get("login", String.class),
                c.get("role", String.class),
                c.get("club", String.class));
    }
}
