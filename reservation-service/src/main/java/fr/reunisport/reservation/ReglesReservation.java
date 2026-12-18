package fr.reunisport.reservation;

import org.springframework.http.HttpStatus;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Les règles de gestion du cahier des charges, rassemblées dans UNE classe.
 * Pas de base de données ici, que du calcul -> très facile à tester (voir ReglesReservationTest).
 * "maintenant" est passé en paramètre pour que les tests puissent choisir la date du jour.
 */
public final class ReglesReservation {

    // Les limites, regroupées ici : pour changer une règle, on change UNE valeur.
    // (Penser aussi au texte du message d'erreur et au test.)
    public static final LocalTime OUVERTURE = LocalTime.of(7, 0);   // RG2
    public static final LocalTime FERMETURE = LocalTime.of(22, 0);  // RG2
    public static final Duration DUREE_MIN = Duration.ofHours(1);   // RG2
    public static final Duration DUREE_MAX = Duration.ofHours(8);   // RG2
    public static final int JOURS_MAX_A_L_AVANCE = 60;              // RG3
    public static final int HEURES_MIN_ANNULATION = 48;             // RG4

    private ReglesReservation() {}

    /** RG2 + RG3. Lève une erreur 400 avec un message clair si une règle n'est pas respectée. */
    public static void verifierCreneau(LocalDate date, LocalTime debut, LocalTime fin, LocalDateTime maintenant) {
        // --- RG2 : horaires et durée
        // isBefore = "est avant", isAfter = "est après"
        if (!debut.isBefore(fin)) {
            throw erreur("L'heure de fin doit être après l'heure de début");
        }
        if (debut.isBefore(OUVERTURE) || fin.isAfter(FERMETURE)) {
            throw erreur("Les réservations sont possibles entre 7 h et 22 h");
        }
        // Durée = heure de fin - heure de début
        Duration duree = Duration.between(debut, fin);
        // compareTo < 0 : plus petit ; > 0 : plus grand ; = 0 : égal (donc 8 h pile est accepté)
        if (duree.compareTo(DUREE_MIN) < 0) {
            throw erreur("Une réservation dure au minimum 1 heure");
        }
        if (duree.compareTo(DUREE_MAX) > 0) {
            throw erreur("Une réservation dure au maximum 8 heures");
        }
        // --- RG3 : ni dans le passé, ni plus de 60 jours à l'avance
        if (LocalDateTime.of(date, debut).isBefore(maintenant)) {
            throw erreur("Impossible de réserver dans le passé");
        }
        if (date.isAfter(maintenant.toLocalDate().plusDays(JOURS_MAX_A_L_AVANCE))) {
            throw erreur("Impossible de réserver plus de 60 jours à l'avance");
        }
    }

    /** RG1 : deux créneaux du même jour se chevauchent-ils ? (se toucher, 12h-12h, est autorisé) */
    public static boolean seChevauchent(LocalTime debut1, LocalTime fin1, LocalTime debut2, LocalTime fin2) {
        // Chacun commence avant la fin de l'autre = ils se gênent.
        // 9h-12h et 11h-13h : 9<13 ET 11<12 -> vrai.   9h-12h et 12h-14h : 12<12 est faux -> pas de conflit.
        return debut1.isBefore(fin2) && debut2.isBefore(fin1);
    }

    /** RG4 : un club peut annuler seulement si la réservation commence dans PLUS de 48 heures. */
    public static boolean peutAnnuler(LocalDate date, LocalTime debut, LocalDateTime maintenant) {
        return LocalDateTime.of(date, debut).isAfter(maintenant.plusHours(HEURES_MIN_ANNULATION));
    }

    /**
     * F8 : à partir des créneaux occupés d'une journée (triés par heure de début),
     * calcule les "trous" libres entre 7 h et 22 h.
     * Exemple : occupé 9h-12h  ->  libres 7h-9h et 12h-22h
     */
    public static List<LocalTime[]> creneauxLibres(List<LocalTime[]> occupesTries) {
        List<LocalTime[]> libres = new ArrayList<>();
        // Le curseur avance dans la journée, de 7 h à 22 h
        LocalTime curseur = OUVERTURE;
        for (LocalTime[] occupe : occupesTries) {
            // Il reste un trou avant ce créneau occupé : c'est du temps libre
            if (occupe[0].isAfter(curseur)) {
                libres.add(new LocalTime[]{curseur, occupe[0]});
            }
            if (occupe[1].isAfter(curseur)) {
                curseur = occupe[1];
            }
        }
        // Du temps libre jusqu'à la fermeture
        if (curseur.isBefore(FERMETURE)) {
            libres.add(new LocalTime[]{curseur, FERMETURE});
        }
        return libres;
    }

    // Raccourci : toutes ces règles répondent 400
    private static ApiException erreur(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, message);
    }
}
