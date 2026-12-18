package fr.reunisport.reservation;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Une réservation : quel club, quel équipement, quel jour, de quelle heure à quelle heure.
 *
 * Chaque service a SA base : ici on ne peut pas faire de clé étrangère vers la table
 * equipement (elle est dans equipement-db). On garde donc juste l'id de l'équipement,
 * plus une COPIE de son nom pour l'affichage (même s'il est désactivé plus tard, RG5).
 */
@Entity
@Table(name = "reservation")
public class Reservation {

    // Clé primaire : numéro unique donné par PostgreSQL
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "equipement_id", nullable = false)
    private Long equipementId;

    // Copie du nom, pour l'afficher sans rappeler le catalogue
    @Column(name = "equipement_nom", nullable = false, length = 100)
    private String equipementNom;

    @Column(name = "club_id", nullable = false)
    private Long clubId; // = "sub" du jeton JWT (id du compte dans auth-service)

    @Column(name = "club_nom", length = 100)
    private String clubNom;

    // Colonne "jour", car "date" est déjà un mot du langage SQL
    @Column(name = "jour", nullable = false)
    private LocalDate date;

    @Column(name = "heure_debut", nullable = false)
    private LocalTime heureDebut;

    @Column(name = "heure_fin", nullable = false)
    private LocalTime heureFin;

    @Column(name = "cree_le", nullable = false)
    private LocalDateTime creeLe = LocalDateTime.now();

    // Constructeur vide, obligatoire pour JPA
    protected Reservation() {}

    public Reservation(Long equipementId, String equipementNom, Long clubId, String clubNom,
                       LocalDate date, LocalTime heureDebut, LocalTime heureFin) {
        this.equipementId = equipementId;
        this.equipementNom = equipementNom;
        this.clubId = clubId;
        this.clubNom = clubNom;
        this.date = date;
        this.heureDebut = heureDebut;
        this.heureFin = heureFin;
    }

    // Getters seulement : une réservation ne se modifie pas, on la crée ou on l'annule
    public Long getId() { return id; }
    public Long getEquipementId() { return equipementId; }
    public String getEquipementNom() { return equipementNom; }
    public Long getClubId() { return clubId; }
    public String getClubNom() { return clubNom; }
    public LocalDate getDate() { return date; }
    public LocalTime getHeureDebut() { return heureDebut; }
    public LocalTime getHeureFin() { return heureFin; }
    public LocalDateTime getCreeLe() { return creeLe; }
}
