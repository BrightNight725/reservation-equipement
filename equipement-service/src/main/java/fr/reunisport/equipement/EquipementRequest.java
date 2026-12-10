package fr.reunisport.equipement;

import jakarta.validation.constraints.*;

/**
 * JSON attendu par POST et PUT /api/equipements (admin).
 * Exemple : {"nom": "Salle Hoarau", "type": "SALLE", "lieu": "Saint-Pierre", "capacite": 150, "actif": true}
 * Toutes les règles sont vérifiées côté serveur (S5) : un champ faux -> 400.
 */
public record EquipementRequest(
        @NotBlank @Size(max = 100)
        String nom,

        @NotBlank
        @Pattern(regexp = "SALLE|TERRAIN|MATERIEL|TRANSPORT", message = "doit être SALLE, TERRAIN, MATERIEL ou TRANSPORT")
        String type,

        @NotBlank @Size(max = 100)
        String lieu,

        @NotNull @Min(0) @Max(100000)
        Integer capacite,

        Boolean actif) {}  // facultatif : null = on ne change pas (ou true à la création)
