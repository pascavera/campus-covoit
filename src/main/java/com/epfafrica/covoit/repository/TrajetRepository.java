package com.epfafrica.covoit.repository;

import com.epfafrica.covoit.entity.StatutTrajet;
import com.epfafrica.covoit.entity.Trajet;
import com.epfafrica.covoit.entity.Utilisateur;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TrajetRepository extends JpaRepository<Trajet, Long> {

    // Query methods derivees
    List<Trajet> findByVilleDepartContainingIgnoreCaseAndVilleArriveeContainingIgnoreCase(
            String villeDepart, String villeArrivee);

    List<Trajet> findByConducteurId(Long conducteurId);

    Page<Trajet> findByStatut(StatutTrajet statut, Pageable pageable);

    // Requete JPQL explicite : recherche multi-criteres avec pagination, utilisee par /api/trajets
    @Query("""
            SELECT t FROM Trajet t
            WHERE (:depart IS NULL OR LOWER(t.villeDepart) LIKE LOWER(CONCAT('%', :depart, '%')))
            AND (:arrivee IS NULL OR LOWER(t.villeArrivee) LIKE LOWER(CONCAT('%', :arrivee, '%')))
            AND (:date IS NULL OR FUNCTION('DATE', t.dateHeureDepart) = :date)
            ORDER BY t.dateHeureDepart ASC
            """)
    Page<Trajet> rechercherTrajets(@Param("depart") String depart,
                                    @Param("arrivee") String arrivee,
                                    @Param("date") java.time.LocalDate date,
                                    Pageable pageable);

    // Requete JPQL pour les statistiques admin (top conducteurs)
    @Query("""
            SELECT t.conducteur, COUNT(t) FROM Trajet t
            GROUP BY t.conducteur
            ORDER BY COUNT(t) DESC
            """)
    List<Object[]> topConducteurs();

    long countByStatut(StatutTrajet statut);
}
