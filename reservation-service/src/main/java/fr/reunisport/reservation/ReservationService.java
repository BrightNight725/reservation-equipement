package fr.reunisport.reservation;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;

/** La logique métier des réservations : applique les règles dans le bon ordre. */
@Service
public class ReservationService {

    private final ReservationRepository reservations;
    private final CatalogueClient catalogue;

    public ReservationService(ReservationRepository reservations, CatalogueClient catalogue) {
        this.reservations = reservations;
        this.catalogue = catalogue;
    }

    /**
     * F4 : créer une réservation.
     * "synchronized" : si deux clubs cliquent EXACTEMENT en même temps sur le même créneau,
     * Java les fait passer l'un après l'autre -> le 2e verra le chevauchement (RG1).
     */
    public synchronized Reservation creer(ReservationRequest demande, UtilisateurConnecte club) {
        // On ignore les secondes : 09:00:42 devient 09:00
        LocalTime debut = demande.heureDebut().withSecond(0).withNano(0);
        LocalTime fin = demande.heureFin().withSecond(0).withNano(0);

        // 1) RG2 + RG3 : horaires, durée, dates -> 400
        ReglesReservation.verifierCreneau(demande.date(), debut, fin, LocalDateTime.now());

        // 2) RG5 : l'équipement existe et est actif ? (appel HTTP au catalogue) -> 404 ou 503
        CatalogueClient.EquipementInfo equipement = catalogue.equipementActif(demande.equipementId());

        // 3) RG1 : créneau déjà pris ? -> 409
        if (reservations.existeChevauchement(equipement.id(), demande.date(), debut, fin)) {
            throw new ApiException(HttpStatus.CONFLICT, "Créneau déjà réservé");
        }

        // 4) Tout est bon : on enregistre (INSERT)
        return reservations.save(new Reservation(equipement.id(), equipement.nom(), club.id(), club.club(),
                demande.date(), debut, fin));
    }

    /** F5 : annuler une de SES réservations. */
    // 404 si elle n'existe pas, 403 si elle est à un autre club, 400 si elle commence dans moins de 48 h
    public void annuler(Long id, UtilisateurConnecte club) {
        Reservation r = reservations.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Réservation introuvable"));
        // RG6 : un club ne touche qu'à SES réservations
        if (!r.getClubId().equals(club.id())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Cette réservation ne vous appartient pas");
        }
        // RG4 : plus de 48 h avant le début
        if (!ReglesReservation.peutAnnuler(r.getDate(), r.getHeureDebut(), LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Annulation impossible : la réservation commence dans moins de 48 heures");
        }
        reservations.delete(r);
    }
}
