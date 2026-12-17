package fr.reunisport.reservation;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Vérifie qu'on sait lire les badges (JWT) fabriqués par auth-service.
 * Les clés ci-dessous sont inventées pour les tests : ce ne sont pas de vrais secrets.
 */
class JwtServiceTest {

    private static final String CLE = "Y2xlLWRlLXRlc3QtcG91ci1qdW5pdC1zZXVsZW1lbnQtMDE=";
    private static final String AUTRE_CLE = "dW5lLWF1dHJlLWNsZS1kZS10ZXN0LXBvdXItanVuaXQtMDI=";
    private static final long UNE_HEURE = 3_600_000;

    private final JwtService jwtService = new JwtService(CLE);

    /** Fabrique un badge comme le fait auth-service : même clé en Base64, mêmes champs. */
    private static String badge(String cle, long dureeMs) {
        return Jwts.builder()
                .subject("2")
                .claim("email", "club.basket@exemple.fr")
                .claim("role", "CLUB")
                .claim("club", "Club de basket")
                .expiration(new Date(System.currentTimeMillis() + dureeMs))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(cle)))
                .compact();
    }

    @Test
    void badgeValide_onRetrouveLUtilisateur() {
        UtilisateurConnecte u = jwtService.lireJeton(badge(CLE, UNE_HEURE));

        assertEquals(2L, u.id());
        assertEquals("club.basket@exemple.fr", u.login());
        assertEquals("CLUB", u.role());
        assertEquals("Club de basket", u.club());
    }

    @Test
    void badgeSigneAvecUneAutreCle_estRefuse() {
        assertThrows(JwtException.class, () -> jwtService.lireJeton(badge(AUTRE_CLE, UNE_HEURE)));
    }

    @Test
    void badgeExpire_estRefuse() {
        assertThrows(JwtException.class, () -> jwtService.lireJeton(badge(CLE, -1000)));
    }
}
