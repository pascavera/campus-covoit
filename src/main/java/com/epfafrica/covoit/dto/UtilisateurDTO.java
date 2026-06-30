package com.epfafrica.covoit.dto;

import com.epfafrica.covoit.entity.Utilisateur;

public record UtilisateurDTO(
        Long id,
        String username,
        String nom,
        String prenom,
        String email,
        String role
) {
    public static UtilisateurDTO fromEntity(Utilisateur u) {
        return new UtilisateurDTO(
                u.getId(),
                u.getUsername(),
                u.getNom(),
                u.getPrenom(),
                u.getEmail(),
                u.getRole().name()
        );
    }
}
