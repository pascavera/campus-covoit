package com.epfafrica.covoit.dto;

import java.util.List;

public record StatsAdminDTO(
        long nombreTotalTrajets,
        long trajetsOuverts,
        long trajetsComplets,
        long trajetsAnnules,
        double tauxRemplissageMoyen,
        List<TopConducteurDTO> topConducteurs
) {
    public record TopConducteurDTO(Long conducteurId, String nomComplet, long nombreTrajets) {
    }
}
