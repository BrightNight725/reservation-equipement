package fr.reunisport.reservation;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtre exécuté AVANT chaque requête (comme un vigile à l'entrée).
 *
 *  - Pas d'en-tête "Authorization"      -> on laisse passer en "visiteur" (le contrôleur décidera)
 *  - En-tête "Bearer <jeton>" valide    -> on range l'utilisateur dans la requête
 *  - Jeton faux / modifié / expiré      -> on répond 401 tout de suite
 *
 * Le même fichier existe dans equipement-service et reservation-service :
 * chaque service vérifie LUI-MÊME la signature (exigence 3.3 et S4).
 */
@Component
public class JwtFilter extends OncePerRequestFilter {

    public static final String ATTRIBUT = "utilisateurConnecte";

    private final JwtService jwtService;

    public JwtFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requete, HttpServletResponse reponse, FilterChain suite)
            throws ServletException, IOException {

        String entete = requete.getHeader("Authorization");

        if (entete != null && entete.startsWith("Bearer ")) {
            String jeton = entete.substring(7); // on enlève "Bearer "
            try {
                requete.setAttribute(ATTRIBUT, jwtService.lireJeton(jeton));
            } catch (JwtException | IllegalArgumentException e) {
                reponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401
                reponse.setContentType("application/json;charset=UTF-8");
                reponse.getWriter().write("{\"erreur\":\"Jeton invalide ou expiré\"}");
                return; // on s'arrête là : la requête n'atteint pas le contrôleur
            }
        }
        suite.doFilter(requete, reponse); // on passe à la suite
    }
}
