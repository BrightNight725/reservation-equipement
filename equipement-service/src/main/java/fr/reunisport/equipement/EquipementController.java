package fr.reunisport.equipement;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Routes du catalogue.
 *   GET  /api/equipements        public  -> équipements ACTIFS (F2, RG5)
 *   GET  /api/equipements/{id}   public  -> détail (404 si désactivé, sauf pour l'admin)
 *   POST /api/equipements        admin   -> ajout (F3), 201
 *   PUT  /api/equipements/{id}   admin   -> modification ou désactivation (F3)
 */
@RestController
@RequestMapping("/api/equipements")
public class EquipementController {

    // Donne accès à la table equipement
    private final EquipementRepository equipements;

    // Spring fournit lui-même le repository : c'est "l'injection de dépendances"
    public EquipementController(EquipementRepository equipements) {
        this.equipements = equipements;
    }

    /**
     * Liste du catalogue. Paramètres facultatifs :
     *   ?type=SALLE      filtre par type
     *   ?tous=true       inclut les désactivés (admin seulement, pour pouvoir les réactiver)
     */
    @GetMapping
    public List<Equipement> lister(@RequestParam(required = false) String type,
                                   @RequestParam(defaultValue = "false") boolean tous,
                                   HttpServletRequest requete) {
        List<Equipement> liste;
        // Voir aussi les désactivés : réservé à l'admin (401 ou 403 sinon)
        if (tous) {
            Acces.exiger(requete, "ADMIN");
            liste = equipements.findAllByOrderByNom();
        } else {
            // RG5 : le public ne voit que les équipements actifs
            liste = equipements.findByActifTrueOrderByNom();
        }
        // Filtre facultatif par type : ?type=SALLE
        if (type != null && !type.isBlank()) {
            liste = liste.stream().filter(e -> e.getType().equals(type)).toList();
        }
        return liste;
    }

    // {id} = le numéro écrit dans l'adresse, récupéré avec @PathVariable
    @GetMapping("/{id}")
    public Equipement detail(@PathVariable Long id, HttpServletRequest requete) {
        Equipement e = trouver(id);
        boolean admin = requete.getAttribute(JwtFilter.ATTRIBUT) instanceof UtilisateurConnecte u
                && "ADMIN".equals(u.role());
        if (!e.isActif() && !admin) {
            // RG5 : un équipement désactivé n'existe plus pour le public (ni pour reservation-service)
            throw new ApiException(HttpStatus.NOT_FOUND, "Équipement introuvable");
        }
        return e;
    }

    // F3 : ajouter. @Valid vérifie les règles de EquipementRequest -> 400 si un champ est faux
    @PostMapping
    @RoleRequis({"ADMIN"})
    @ResponseStatus(HttpStatus.CREATED)
    public Equipement ajouter(@Valid @RequestBody EquipementRequest demande, HttpServletRequest requete) {
        Acces.exiger(requete, "ADMIN");
        Equipement e = new Equipement(demande.nom().trim(), demande.type(), demande.lieu().trim(), demande.capacite());
        if (demande.actif() != null) {
            e.setActif(demande.actif());
        }
        return equipements.save(e); // save() = INSERT (requête préparée)
    }

    // F3 : modifier, ou désactiver avec "actif": false
    @PutMapping("/{id}")
    @RoleRequis({"ADMIN"})
    public Equipement modifier(@PathVariable Long id, @Valid @RequestBody EquipementRequest demande,
                               HttpServletRequest requete) {
        Acces.exiger(requete, "ADMIN");
        Equipement e = trouver(id);
        e.setNom(demande.nom().trim());
        e.setType(demande.type());
        e.setLieu(demande.lieu().trim());
        e.setCapacite(demande.capacite());
        if (demande.actif() != null) {
            e.setActif(demande.actif()); // actif=false -> désactivation (RG5)
        }
        return equipements.save(e); // save() sur un objet qui a un id = UPDATE
    }

    // Cherche par numéro, ou répond 404 s'il n'existe pas
    private Equipement trouver(Long id) {
        return equipements.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Équipement introuvable"));
    }
}
