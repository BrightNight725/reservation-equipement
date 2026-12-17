package fr.reunisport.reservation;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

/**
 * Version "lecture seule" du JwtService de auth-service :
 * ce service ne FABRIQUE pas de jetons, il vérifie seulement leur signature
 * avec la même clé partagée JWT_SECRET (lue dans le .env, S2).
 */
@Service
public class JwtService {

    private final SecretKey cle;

    public JwtService(@Value("${jwt.secret}") String secret) {
        // JWT_SECRET est écrite en Base64 : on la décode comme le fait auth-service,
        // sinon les deux clés sont différentes et tous les badges sont refusés (401).
        this.cle = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    /** Vérifie signature + expiration. Lève une JwtException si le jeton n'est pas bon. */
    public UtilisateurConnecte lireJeton(String jeton) {
        // verifyWith(cle) : recalcule la signature. Un badge modifié ou expiré lève une JwtException
        Claims c = Jwts.parser().verifyWith(cle).build()
                .parseSignedClaims(jeton)
                .getPayload();
        return new UtilisateurConnecte(
                Long.parseLong(c.getSubject()),
                c.get("email", String.class), // auth-service identifie les comptes par e-mail
                c.get("role", String.class),
                c.get("club", String.class));
    }
}
