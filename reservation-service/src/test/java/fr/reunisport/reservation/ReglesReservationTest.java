package fr.reunisport.reservation;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * T7 : tests unitaires des règles RG1 à RG4 (+ F8).
 * Commande :  cd reservation-service  puis  mvn test
 *
 * On FIXE "maintenant" au mercredi 10 décembre 2026 à 10 h : les tests donnent
 * toujours le même résultat, quel que soit le jour où on les lance.
 */
class ReglesReservationTest {

    private static final LocalDateTime MAINTENANT = LocalDateTime.of(2026, 12, 10, 10, 0);
    private static final LocalDate SAMEDI = LocalDate.of(2026, 12, 13);

    private static LocalTime h(int heure) {
        return LocalTime.of(heure, 0);
    }

    private static String messageErreur(LocalDate date, LocalTime debut, LocalTime fin) {
        return assertThrows(ApiException.class,
                () -> ReglesReservation.verifierCreneau(date, debut, fin, MAINTENANT)).getMessage();
    }

    // ---------------- RG1 : chevauchement ----------------

    @Test
    void rg1_scenarioDuCahierDesCharges_9h12h_et_11h13h_seChevauchent() {
        assertTrue(ReglesReservation.seChevauchent(h(9), h(12), h(11), h(13)));
    }

    @Test
    void rg1_creneauxQuiSeTouchent_neSeChevauchentPas() {
        assertFalse(ReglesReservation.seChevauchent(h(9), h(12), h(12), h(14)));
    }

    @Test
    void rg1_creneauInclusDansUnAutre_seChevauche() {
        assertTrue(ReglesReservation.seChevauchent(h(8), h(18), h(10), h(11)));
    }

    // ---------------- RG2 : durée et horaires ----------------

    @Test
    void rg2_creneauValide_9h12h_estAccepte() {
        assertDoesNotThrow(() -> ReglesReservation.verifierCreneau(SAMEDI, h(9), h(12), MAINTENANT));
    }

    @Test
    void rg2_moinsDUneHeure_estRefuse() {
        assertEquals("Une réservation dure au minimum 1 heure",
                messageErreur(SAMEDI, h(9), LocalTime.of(9, 30)));
    }

    @Test
    void rg2_plusDe8Heures_estRefuse() {
        assertEquals("Une réservation dure au maximum 8 heures", messageErreur(SAMEDI, h(8), h(17)));
    }

    @Test
    void rg2_exactement8Heures_estAccepte() {
        assertDoesNotThrow(() -> ReglesReservation.verifierCreneau(SAMEDI, h(8), h(16), MAINTENANT));
    }

    @Test
    void rg2_avant7h_ouApres22h_estRefuse() {
        assertEquals("Les réservations sont possibles entre 7 h et 22 h", messageErreur(SAMEDI, h(6), h(8)));
        assertEquals("Les réservations sont possibles entre 7 h et 22 h", messageErreur(SAMEDI, h(20), h(23)));
    }

    @Test
    void rg2_finAvantDebut_estRefuse() {
        assertEquals("L'heure de fin doit être après l'heure de début", messageErreur(SAMEDI, h(12), h(9)));
    }

    // ---------------- RG3 : dates ----------------

    @Test
    void rg3_hier_estRefuse() {
        assertEquals("Impossible de réserver dans le passé", messageErreur(MAINTENANT.toLocalDate().minusDays(1), h(9), h(12)));
    }

    @Test
    void rg3_aujourdhuiMaisHeureDejaPassee_estRefuse() {
        assertEquals("Impossible de réserver dans le passé", messageErreur(MAINTENANT.toLocalDate(), h(8), h(9)));
    }

    @Test
    void rg3_dans60Jours_estAccepte_maisPas61() {
        LocalDate dans60 = MAINTENANT.toLocalDate().plusDays(60);
        assertDoesNotThrow(() -> ReglesReservation.verifierCreneau(dans60, h(9), h(12), MAINTENANT));
        assertEquals("Impossible de réserver plus de 60 jours à l'avance", messageErreur(dans60.plusDays(1), h(9), h(12)));
    }

    // ---------------- RG4 : annulation 48 h avant ----------------

    @Test
    void rg4_annulationPlusDe48hAvant_estPossible() {
        assertTrue(ReglesReservation.peutAnnuler(SAMEDI, h(9), MAINTENANT));        // dans 71 h
    }

    @Test
    void rg4_annulationMoinsDe48hAvant_estRefusee() {
        assertFalse(ReglesReservation.peutAnnuler(LocalDate.of(2026, 12, 11), h(9), MAINTENANT)); // dans 23 h
    }

    // ---------------- F8 : créneaux libres ----------------

    @Test
    void f8_unCreneauOccupe9h12h_donneDeuxCreneauxLibres() {
        List<LocalTime[]> libres = ReglesReservation.creneauxLibres(List.<LocalTime[]>of(new LocalTime[]{h(9), h(12)}));
        assertEquals(2, libres.size());
        assertArrayEquals(new LocalTime[]{h(7), h(9)}, libres.get(0));
        assertArrayEquals(new LocalTime[]{h(12), h(22)}, libres.get(1));
    }

    @Test
    void f8_journeeVide_toutEstLibre() {
        List<LocalTime[]> libres = ReglesReservation.creneauxLibres(List.of());
        assertEquals(1, libres.size());
        assertArrayEquals(new LocalTime[]{h(7), h(22)}, libres.get(0));
    }
}
