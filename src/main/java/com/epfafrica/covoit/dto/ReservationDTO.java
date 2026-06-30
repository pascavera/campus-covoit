package com.epfafrica.covoit.dto;

import com.epfafrica.covoit.entity.Reservation;

import java.time.LocalDateTime;

public record ReservationDTO(
        Long id,
        Long trajetId,
        String villeDepart,
        String villeArrivee,
        LocalDateTime dateHeureDepart,
        Long passagerId,
        String passagerNomComplet,
        int nbPlaces,
        String statut,
        LocalDateTime dateReservation
) {
    public static ReservationDTO fromEntity(Reservation r) {
        return new ReservationDTO(
                r.getId(),
                r.getTrajet().getId(),
                r.getTrajet().getVilleDepart(),
                r.getTrajet().getVilleArrivee(),
                r.getTrajet().getDateHeureDepart(),
                r.getPassager().getId(),
                r.getPassager().getPrenom() + " " + r.getPassager().getNom(),
                r.getNbPlaces(),
                r.getStatut().name(),
                r.getDateReservation()
        );
    }
}
