package com.epfafrica.covoit.service;

import com.epfafrica.covoit.dto.StatsAdminDTO;
import com.epfafrica.covoit.dto.UtilisateurDTO;
import com.epfafrica.covoit.entity.StatutTrajet;
import com.epfafrica.covoit.entity.Trajet;
import com.epfafrica.covoit.entity.Utilisateur;
import com.epfafrica.covoit.exception.RessourceNonTrouveeException;
import com.epfafrica.covoit.repository.TrajetRepository;
import com.epfafrica.covoit.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UtilisateurRepository utilisateurRepository;
    private final TrajetRepository trajetRepository;

    public List<UtilisateurDTO> getTousLesUtilisateurs() {
        return utilisateurRepository.findAll().stream()
                .map(UtilisateurDTO::fromEntity)
                .toList();
    }

    @Transactional
    public void supprimerUtilisateur(Long id) {
        if (!utilisateurRepository.existsById(id)) {
            throw new RessourceNonTrouveeException("Utilisateur introuvable avec l'id : " + id);
        }
        utilisateurRepository.deleteById(id);
    }

    // Bonus : statistiques admin
    public StatsAdminDTO getStatistiques() {
        long total = trajetRepository.count();
        long ouverts = trajetRepository.countByStatut(StatutTrajet.OUVERT);
        long complets = trajetRepository.countByStatut(StatutTrajet.COMPLET);
        long annules = trajetRepository.countByStatut(StatutTrajet.ANNULE);

        double tauxRemplissageMoyen = trajetRepository.findAll().stream()
                .filter(t -> t.getStatut() != StatutTrajet.ANNULE)
                .mapToDouble(t -> (double) (t.getPlacesTotal() - t.getPlacesDisponibles()) / t.getPlacesTotal())
                .average()
                .orElse(0.0);

        List<StatsAdminDTO.TopConducteurDTO> topConducteurs = trajetRepository.topConducteurs().stream()
                .limit(5)
                .map(row -> {
                    Utilisateur conducteur = (Utilisateur) row[0];
                    Long nombreTrajets = (Long) row[1];
                    return new StatsAdminDTO.TopConducteurDTO(
                            conducteur.getId(),
                            conducteur.getPrenom() + " " + conducteur.getNom(),
                            nombreTrajets
                    );
                })
                .toList();

        return new StatsAdminDTO(total, ouverts, complets, annules,
                Math.round(tauxRemplissageMoyen * 1000.0) / 10.0, topConducteurs);
    }
}
