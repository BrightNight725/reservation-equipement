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

    // Constructeur privé : cette classe est une boîte à outils, on n'en crée pas d'objet
    private Acces() {}

    public static UtilisateurConnecte exiger(HttpServletRequest requete, String... rolesAutorises) {
        // JwtFilter a rangé l'utilisateur dans la requête si le badge était bon
        Object attribut = requete.getAttribute(JwtFilter.ATTRIBUT);
        // Rien de rangé = pas de badge : on ne sait pas QUI c'est -> 401
        if (!(attribut instanceof UtilisateurConnecte utilisateur)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Authentification requise"); // 401
        }
        // On sait qui c'est, mais il n'a pas le bon rôle -> 403
        if (rolesAutorises.length > 0 && !Arrays.asList(rolesAutorises).contains(utilisateur.role())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Rôle insuffisant"); // 403
        }
        return utilisateur;
    }
}
