package com.epfafrica.covoit.dto;

import com.epfafrica.covoit.entity.Trajet;

import java.time.LocalDateTime;

public record TrajetDTO(
        Long id,
        String villeDepart,
        String villeArrivee,
        LocalDateTime dateHeureDepart,
        int placesTotal,
        int placesDisponibles,
        double prixParPlace,
        String statut,
        Long conducteurId,
        String conducteurNomComplet
) {
    public static TrajetDTO fromEntity(Trajet t) {
        return new TrajetDTO(
                t.getId(),
                t.getVilleDepart(),
                t.getVilleArrivee(),
                t.getDateHeureDepart(),
                t.getPlacesTotal(),
                t.getPlacesDisponibles(),
                t.getPrixParPlace(),
                t.getStatut().name(),
                t.getConducteur().getId(),
                t.getConducteur().getPrenom() + " " + t.getConducteur().getNom()
        );
    }
}
