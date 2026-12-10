package fr.reunisport.reservation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Map;

/**
 * Transforme TOUTES les erreurs en réponse JSON propre : {"erreur": "message"}.
 * Important pour la sécurité : on ne renvoie jamais le détail technique Java au client.
 */
@RestControllerAdvice
public class GestionErreurs {

    private static final Logger log = LoggerFactory.getLogger(GestionErreurs.class);

    private ResponseEntity<Map<String, String>> reponse(HttpStatus statut, String message) {
        return ResponseEntity.status(statut).body(Map.of("erreur", message));
    }

    // Nos erreurs métier (401, 403, 404, 409, 429...)
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Map<String, String>> metier(ApiException e) {
        return reponse(e.getStatut(), e.getMessage());
    }

    // Un champ ne respecte pas @NotBlank, @Size, @Pattern... -> 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> validation(MethodArgumentNotValidException e) {
        var champ = e.getBindingResult().getFieldErrors().get(0);
        return reponse(HttpStatus.BAD_REQUEST, champ.getField() + " : " + champ.getDefaultMessage());
    }

    // JSON mal formé, paramètre manquant ou du mauvais type (ex : /equipements/abc au lieu d'un nombre) -> 400
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    public ResponseEntity<Map<String, String>> illisible(Exception e) {
        return reponse(HttpStatus.BAD_REQUEST, "Données invalides");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, String>> introuvable(Exception e) {
        return reponse(HttpStatus.NOT_FOUND, "Route introuvable");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, String>> methode(Exception e) {
        return reponse(HttpStatus.METHOD_NOT_ALLOWED, "Méthode non autorisée");
    }

    // Tout le reste : on note le détail dans les logs du serveur, le client ne voit qu'un message neutre
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> inattendue(Exception e) {
        log.error("Erreur inattendue", e);
        return reponse(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur");
    }
}
