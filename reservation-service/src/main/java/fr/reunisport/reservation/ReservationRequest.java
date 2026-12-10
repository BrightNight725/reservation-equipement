package fr.reunisport.reservation;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * JSON attendu par POST /api/reservations :
 *   {"equipementId": 1, "date": "2026-12-13", "heureDebut": "09:00", "heureFin": "12:00"}
 * Une date ou une heure mal écrite -> 400 automatiquement (Jackson n'arrive pas à la lire).
 * Le club n'est PAS dans le JSON : on le prend dans le jeton (sinon on pourrait réserver au nom d'un autre).
 */
public record ReservationRequest(
        @NotNull @Positive Long equipementId,
        @NotNull LocalDate date,
        @NotNull LocalTime heureDebut,
        @NotNull LocalTime heureFin) {}
