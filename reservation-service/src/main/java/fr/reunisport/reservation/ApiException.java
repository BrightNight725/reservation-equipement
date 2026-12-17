package fr.reunisport.reservation;

import org.springframework.http.HttpStatus;

/**
 * Erreur "métier" avec son code HTTP (401, 403, 404, 409...).
 * On la lance avec : throw new ApiException(HttpStatus.CONFLICT, "Ce login existe déjà");
 * et GestionErreurs la transforme en réponse JSON {"erreur": "..."}.
 */
public class ApiException extends RuntimeException {

    // Le code HTTP à renvoyer au client
    private final HttpStatus statut;

    public ApiException(HttpStatus statut, String message) {
        super(message);
        this.statut = statut;
    }

    public HttpStatus getStatut() {
        return statut;
    }
}
