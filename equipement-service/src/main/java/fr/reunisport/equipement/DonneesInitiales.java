package fr.reunisport.equipement;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** T4 : les 5 équipements de test, créés seulement si la table est vide (premier démarrage). */
@Component
public class DonneesInitiales implements CommandLineRunner {

    private final EquipementRepository equipements;

    public DonneesInitiales(EquipementRepository equipements) {
        this.equipements = equipements;
    }

    @Override
    public void run(String... args) {
        // Table déjà remplie : on ne recrée rien
        if (equipements.count() > 0) {
            return;
        }
        equipements.save(new Equipement("Salle Hoarau", "SALLE", "Saint-Pierre", 150));
        equipements.save(new Equipement("Terrain de football de Champ Fleuri", "TERRAIN", "Saint-Denis", 22));
        equipements.save(new Equipement("Kit d'entraînement basket", "MATERIEL", "Saint-Paul", 12));
        equipements.save(new Equipement("Salle multisports des Tamarins", "SALLE", "Le Tampon", 80));
        equipements.save(new Equipement("Minibus de la ligue", "TRANSPORT", "Saint-Denis", 9));
    }
}
