package com.epfafrica.covoit.dto;

import com.epfafrica.covoit.entity.Avis;

import java.time.LocalDateTime;

public record AvisDTO(
        Long id,
        Long trajetId,
        Long auteurId,
        String auteurNomComplet,
        Long conducteurId,
        int note,
        String commentaire,
        LocalDateTime dateAvis
) {
    public static AvisDTO fromEntity(Avis a) {
        return new AvisDTO(
                a.getId(),
                a.getTrajet().getId(),
                a.getAuteur().getId(),
                a.getAuteur().getPrenom() + " " + a.getAuteur().getNom(),
                a.getConducteur().getId(),
                a.getNote(),
                a.getCommentaire(),
                a.getDateAvis()
        );
    }
}
