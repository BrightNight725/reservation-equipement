package fr.reunisport.reservation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Accès à la table reservation. Spring Data écrit le SQL à partir du nom des méthodes.
 */
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /**
     * RG1 : existe-t-il déjà une réservation qui CHEVAUCHE le créneau demandé ?
     * Deux créneaux [d1, f1] et [d2, f2] se chevauchent si  d1 < f2  ET  d2 < f1.
     * (9h-12h et 12h-14h ne se chevauchent pas : on peut enchaîner.)
     * Requête JPQL avec paramètres nommés :xxx -> requête préparée, pas d'injection SQL (S5).
     */
    @Query("""
            SELECT COUNT(r) > 0 FROM Reservation r
            WHERE r.equipementId = :equipementId
              AND r.date = :date
              AND r.heureDebut < :fin
              AND r.heureFin > :debut
            """)
    boolean existeChevauchement(@Param("equipementId") Long equipementId, @Param("date") LocalDate date,
                                @Param("debut") LocalTime debut, @Param("fin") LocalTime fin);

    // RG6 : les réservations d'UN club
    List<Reservation> findByClubIdOrderByDateAscHeureDebutAsc(Long clubId);

    // F6 (admin) : les 4 combinaisons de filtres
    List<Reservation> findAllByOrderByDateAscHeureDebutAsc();
    List<Reservation> findByEquipementIdOrderByDateAscHeureDebutAsc(Long equipementId);
    List<Reservation> findByDateOrderByHeureDebutAsc(LocalDate date);
    List<Reservation> findByEquipementIdAndDateOrderByHeureDebutAsc(Long equipementId, LocalDate date);
}
