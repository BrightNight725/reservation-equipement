package fr.reunisport.equipement;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * Accès à la table equipement. Spring Data écrit le SQL à partir du nom de la méthode :
 *   findByActifTrueOrderByNom()  ->  SELECT * FROM equipement WHERE actif = true ORDER BY nom
 */
public interface EquipementRepository extends JpaRepository<Equipement, Long> {
    List<Equipement> findByActifTrueOrderByNom();
    List<Equipement> findAllByOrderByNom();
}
