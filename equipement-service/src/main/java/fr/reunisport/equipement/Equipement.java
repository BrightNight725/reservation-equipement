package fr.reunisport.equipement;

import jakarta.persistence.*;

/**
 * Un équipement de la ligue : salle, terrain, matériel ou transport.
 * Table "equipement" dans la base equipement-db.
 *
 * RG5 : on ne SUPPRIME jamais un équipement, on le DÉSACTIVE (actif = false).
 * Il disparaît du catalogue mais les anciennes réservations qui le citent restent valables.
 */
@Entity
@Table(name = "equipement")
public class Equipement {

    // Clé primaire : numéro unique donné par PostgreSQL
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    // nullable = false : colonne obligatoire
    @Column(nullable = false, length = 20)
    private String type; // SALLE, TERRAIN, MATERIEL, TRANSPORT

    @Column(nullable = false, length = 100)
    private String lieu;

    @Column(nullable = false)
    private int capacite; // nombre de personnes (ou d'unités pour le matériel)

    @Column(nullable = false)
    // RG5 : true = visible dans le catalogue, false = désactivé
    private boolean actif = true;

    // Constructeur vide, obligatoire pour JPA
    protected Equipement() {}

    public Equipement(String nom, String type, String lieu, int capacite) {
        this.nom = nom;
        this.type = type;
        this.lieu = lieu;
        this.capacite = capacite;
    }

    // Getters : lire une valeur. Ce sont eux qui donnent les champs du JSON renvoyé.
    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getType() { return type; }
    public String getLieu() { return lieu; }
    public int getCapacite() { return capacite; }
    public boolean isActif() { return actif; }

    // Setters : modifier une valeur
    public void setNom(String nom) { this.nom = nom; }
    public void setType(String type) { this.type = type; }
    public void setLieu(String lieu) { this.lieu = lieu; }
    public void setCapacite(int capacite) { this.capacite = capacite; }
    public void setActif(boolean actif) { this.actif = actif; }
}
