package fr.reunisport.reservation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

/** Point de départ du service Réservations (F4, F5, F6, F8 et règles RG1 à RG6). */
@SpringBootApplication
public class ReservationApplication {
    public static void main(String[] args) {
        // Les conteneurs Docker sont à l'heure UTC par défaut. Les règles RG3 et RG4
        // ("pas dans le passé", "plus de 48 h") doivent utiliser l'heure de La Réunion.
        TimeZone.setDefault(TimeZone.getTimeZone("Indian/Reunion"));
        SpringApplication.run(ReservationApplication.class, args);
    }
}
