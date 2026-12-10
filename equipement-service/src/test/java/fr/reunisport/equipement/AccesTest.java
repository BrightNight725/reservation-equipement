package fr.reunisport.equipement;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests du contrôle d'accès (S4) : 401 sans jeton, 403 avec le mauvais rôle.
 * MockHttpServletRequest = une fausse requête HTTP créée juste pour le test.
 */
class AccesTest {

    @Test
    void sansJetonOnObtient401() {
        MockHttpServletRequest requete = new MockHttpServletRequest();
        ApiException e = assertThrows(ApiException.class, () -> Acces.exiger(requete, "ADMIN"));
        assertEquals(HttpStatus.UNAUTHORIZED, e.getStatut());
    }

    @Test
    void unClubSurUneRouteAdminObtient403() {
        MockHttpServletRequest requete = new MockHttpServletRequest();
        requete.setAttribute(JwtFilter.ATTRIBUT, new UtilisateurConnecte(2L, "handball-stpierre", "CLUB", "Handball"));
        ApiException e = assertThrows(ApiException.class, () -> Acces.exiger(requete, "ADMIN"));
        assertEquals(HttpStatus.FORBIDDEN, e.getStatut());
    }

    @Test
    void unAdminPasse() {
        MockHttpServletRequest requete = new MockHttpServletRequest();
        requete.setAttribute(JwtFilter.ATTRIBUT, new UtilisateurConnecte(1L, "admin", "ADMIN", null));
        assertEquals("admin", Acces.exiger(requete, "ADMIN").login());
    }
}
