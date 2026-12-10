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

    private final EquipementRepository equipements;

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
        if (tous) {
            Acces.exiger(requete, "ADMIN");
            liste = equipements.findAllByOrderByNom();
        } else {
            liste = equipements.findByActifTrueOrderByNom();
        }
        if (type != null && !type.isBlank()) {
            liste = liste.stream().filter(e -> e.getType().equals(type)).toList();
        }
        return liste;
    }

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

    private Equipement trouver(Long id) {
        return equipements.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Équipement introuvable"));
    }
}
