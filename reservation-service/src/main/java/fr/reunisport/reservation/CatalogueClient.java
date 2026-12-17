package fr.reunisport.reservation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Appelle equipement-service (le catalogue) PAR SON API HTTP (jamais par sa base de données).
 * Adresse : http://equipement-service:8080 -> le NOM du service Docker (T5).
 *
 * T6 : si le catalogue est arrêté, on ne plante pas : on renvoie 503 avec un message clair.
 */
@Component
public class CatalogueClient {

    private static final Logger log = LoggerFactory.getLogger(CatalogueClient.class);

    /** Ce qu'on récupère du catalogue (on ignore les autres champs). */
    public record EquipementInfo(Long id, String nom, String type, boolean actif) {}

    // L'outil qui envoie des requêtes HTTP à un autre service
    private final RestClient client;

    public CatalogueClient(@Value("${catalogue.url}") String urlCatalogue) {
        // Délais max : on n'attend pas indéfiniment un service qui ne répond pas
        SimpleClientHttpRequestFactory reglages = new SimpleClientHttpRequestFactory();
        reglages.setConnectTimeout(2000); // 2 secondes pour se connecter
        reglages.setReadTimeout(3000);    // 3 secondes pour recevoir la réponse
        this.client = RestClient.builder().baseUrl(urlCatalogue).requestFactory(reglages).build();
    }

    /** Renvoie l'équipement s'il existe ET est actif, sinon lève 404 (ou 503 si le catalogue est en panne). */
    public EquipementInfo equipementActif(Long id) {
        try {
            // GET http://equipement-service:8080/api/equipements/3 , puis lecture du JSON reçu
            EquipementInfo e = client.get()
                    .uri("/api/equipements/{id}", id)  // {id} est encodé proprement, pas de concaténation
                    .retrieve()
                    .body(EquipementInfo.class);
            if (e == null || !e.actif()) {
                throw new ApiException(HttpStatus.NOT_FOUND, "Équipement introuvable ou désactivé");
            }
            return e;
        } catch (HttpClientErrorException.NotFound ex) {
            // RG5 : le catalogue répond 404 pour un équipement désactivé
            throw new ApiException(HttpStatus.NOT_FOUND, "Équipement introuvable ou désactivé");
        } catch (RestClientException ex) {
            // Conteneur arrêté, nom introuvable, délai dépassé, erreur 500 du catalogue...
            log.error("Catalogue injoignable : {}", ex.getMessage());
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Le service Équipements est momentanément indisponible. Réessayez dans quelques instants.");
        }
    }
}
