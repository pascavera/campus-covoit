package com.epfafrica.covoit.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ErreurDTO(
        LocalDateTime horodatage,
        int statut,
        String erreur,
        String message,
        String chemin,
        List<String> details
) {
    public ErreurDTO(int statut, String erreur, String message, String chemin) {
        this(LocalDateTime.now(), statut, erreur, message, chemin, null);
    }

    public ErreurDTO(int statut, String erreur, String message, String chemin, List<String> details) {
        this(LocalDateTime.now(), statut, erreur, message, chemin, details);
    }
}
