package fr.reunisport.reservation;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** GET /health : utilisé par le healthcheck de docker-compose.yml (T11). */
@RestController
public class SanteController {
    @GetMapping("/health")
    public Map<String, String> sante() {
        return Map.of("statut", "ok", "service", "reservation");
    }
}
