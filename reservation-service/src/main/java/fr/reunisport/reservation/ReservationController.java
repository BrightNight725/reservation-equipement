package fr.reunisport.reservation;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Routes des réservations.
 *   POST   /api/reservations                       club   -> créer (201, 400, 404, 409, 503)
 *   GET    /api/reservations/mes                   club   -> mes réservations (RG6)
 *   GET    /api/reservations?equipement=&date=     admin  -> toutes, filtrées (F6)
 *   DELETE /api/reservations/{id}                  club   -> annuler (204, RG4, RG6)
 *   GET    /api/reservations/creneaux?equipement=&date=   -> créneaux libres d'une journée (F8)
 */
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService service;
    private final ReservationRepository reservations;

    public ReservationController(ReservationService service, ReservationRepository reservations) {
        this.service = service;
        this.reservations = reservations;
    }

    // F4 : créer -> 201. Le club vient du badge, jamais du JSON (sinon on pourrait réserver pour un autre)
    @PostMapping
    @RoleRequis({"CLUB"})
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation creer(@Valid @RequestBody ReservationRequest demande, HttpServletRequest requete) {
        UtilisateurConnecte club = Acces.exiger(requete, "CLUB");
        return service.creer(demande, club);
    }

    // F5 + RG6 : uniquement les réservations du club connecté
    @GetMapping("/mes")
    @RoleRequis({"CLUB"})
    public List<Reservation> mesReservations(HttpServletRequest requete) {
        UtilisateurConnecte club = Acces.exiger(requete, "CLUB");
        return reservations.findByClubIdOrderByDateAscHeureDebutAsc(club.id());
    }

    // F6 : toutes les réservations, réservé à l'admin
    @GetMapping
    @RoleRequis({"ADMIN"})
    public List<Reservation> toutes(@RequestParam(required = false) Long equipement,
                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                    HttpServletRequest requete) {
        Acces.exiger(requete, "ADMIN");
        // Filtres facultatifs : équipement, date, les deux, ou aucun
        if (equipement != null && date != null) {
            return reservations.findByEquipementIdAndDateOrderByHeureDebutAsc(equipement, date);
        } else if (equipement != null) {
            return reservations.findByEquipementIdOrderByDateAscHeureDebutAsc(equipement);
        } else if (date != null) {
            return reservations.findByDateOrderByHeureDebutAsc(date);
        }
        return reservations.findAllByOrderByDateAscHeureDebutAsc();
    }

    // F5 : annuler. Les règles RG4 et RG6 sont vérifiées dans ReservationService
    @DeleteMapping("/{id}")
    @RoleRequis({"CLUB"})
    @ResponseStatus(HttpStatus.NO_CONTENT) // 204 : supprimé, pas de contenu à renvoyer
    public void annuler(@PathVariable Long id, HttpServletRequest requete) {
        UtilisateurConnecte club = Acces.exiger(requete, "CLUB");
        service.annuler(id, club);
    }

    /** F8 : on ne renvoie que les HORAIRES occupés (pas le nom des autres clubs : RG6 / RGPD). */
    @GetMapping("/creneaux")
    @RoleRequis({"CLUB", "ADMIN"})
    public Map<String, Object> creneaux(@RequestParam Long equipement,
                                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                        HttpServletRequest requete) {
        Acces.exiger(requete, "CLUB", "ADMIN");
        List<LocalTime[]> occupes = reservations.findByEquipementIdAndDateOrderByHeureDebutAsc(equipement, date)
                .stream().map(r -> new LocalTime[]{r.getHeureDebut(), r.getHeureFin()}).toList();

        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("equipement", equipement);
        reponse.put("date", date);
        reponse.put("occupes", enJson(occupes));
        reponse.put("libres", enJson(ReglesReservation.creneauxLibres(occupes)));
        return reponse;
    }

    // Transforme chaque créneau en {"debut": ..., "fin": ...}
    private List<Map<String, LocalTime>> enJson(List<LocalTime[]> creneaux) {
        return creneaux.stream().map(c -> Map.of("debut", c[0], "fin", c[1])).toList();
    }
}
