package fr.reunisport.equipement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

/** Point de départ du service Équipements (le catalogue) (F2, F3). */
@SpringBootApplication
public class EquipementApplication {
    public static void main(String[] args) {
        // Heure de La Réunion (les conteneurs sont en UTC par défaut) : dates des logs et des données
        TimeZone.setDefault(TimeZone.getTimeZone("Indian/Reunion"));
        SpringApplication.run(EquipementApplication.class, args);
    }
}
