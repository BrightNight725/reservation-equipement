package fr.reunisport.reservation;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;

import java.util.Arrays;

/**
 * Contrôle d'accès (S4) : appelé au début de chaque route protégée.
 *   Acces.exiger(requete, "ADMIN")  -> 401 si pas connecté, 403 si pas admin.
 * Appelé automatiquement par ControleRoles pour les routes marquées @RoleRequis,
 * et dans le contrôleur pour récupérer l'utilisateur connecté.
 */
public final class Acces {

    private Acces() {}

    public static UtilisateurConnecte exiger(HttpServletRequest requete, String... rolesAutorises) {
        Object attribut = requete.getAttribute(JwtFilter.ATTRIBUT);
        if (!(attribut instanceof UtilisateurConnecte utilisateur)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Authentification requise"); // 401
        }
        if (rolesAutorises.length > 0 && !Arrays.asList(rolesAutorises).contains(utilisateur.role())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Rôle insuffisant"); // 403
        }
        return utilisateur;
    }
}
