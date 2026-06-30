package com.epfafrica.covoit.repository;

import com.epfafrica.covoit.entity.Avis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AvisRepository extends JpaRepository<Avis, Long> {

    List<Avis> findByConducteurId(Long conducteurId);

    @Query("SELECT AVG(a.note) FROM Avis a WHERE a.conducteur.id = :conducteurId")
    Double moyenneNoteConducteur(@Param("conducteurId") Long conducteurId);
}
