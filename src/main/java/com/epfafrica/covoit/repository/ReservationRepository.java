package com.epfafrica.covoit.repository;

import com.epfafrica.covoit.entity.Reservation;
import com.epfafrica.covoit.entity.StatutReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByPassagerId(Long passagerId);

    List<Reservation> findByTrajetId(Long trajetId);

    Optional<Reservation> findByTrajetIdAndPassagerIdAndStatut(
            Long trajetId, Long passagerId, StatutReservation statut);

    @Query("SELECT r FROM Reservation r WHERE r.trajet.id = :trajetId AND r.statut = 'CONFIRMEE'")
    List<Reservation> findReservationsConfirmeesParTrajet(@Param("trajetId") Long trajetId);
}
