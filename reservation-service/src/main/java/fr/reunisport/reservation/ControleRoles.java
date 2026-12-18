package fr.reunisport.reservation;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * "Intercepteur" : exécuté juste avant la méthode du contrôleur, et AVANT la lecture du corps JSON.
 * Si la méthode porte @RoleRequis, on vérifie le jeton et le rôle (401 / 403, exigence S4).
 * Ordre complet d'une requête :  JwtFilter -> ControleRoles -> lecture/validation du JSON -> contrôleur
 */
@Component
public class ControleRoles implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest requete, HttpServletResponse reponse, Object cible) {
        if (cible instanceof HandlerMethod methode) {
            // Y a-t-il @RoleRequis au-dessus de la méthode appelée ?
            RoleRequis annotation = methode.getMethodAnnotation(RoleRequis.class);
            if (annotation != null) {
                Acces.exiger(requete, annotation.value()); // lève 401 ou 403 si besoin
            }
        }
        return true; // on continue vers le contrôleur
    }
}
