package com.epfafrica.covoit.service;

import com.epfafrica.covoit.dto.AvisDTO;
import com.epfafrica.covoit.dto.AvisRequest;
import com.epfafrica.covoit.entity.Avis;
import com.epfafrica.covoit.entity.Reservation;
import com.epfafrica.covoit.entity.StatutReservation;
import com.epfafrica.covoit.entity.Trajet;
import com.epfafrica.covoit.entity.Utilisateur;
import com.epfafrica.covoit.exception.AccesRefuseException;
import com.epfafrica.covoit.exception.ConflitMetierException;
import com.epfafrica.covoit.repository.AvisRepository;
import com.epfafrica.covoit.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service bonus : un passager note le conducteur (1 a 5) apres un trajet termine.
 */
@Service
@RequiredArgsConstructor
public class AvisService {

    private final AvisRepository avisRepository;
    private final ReservationRepository reservationRepository;
    private final TrajetService trajetService;
    private final UtilisateurCourantService utilisateurCourantService;

    @Transactional
    public AvisDTO laisserAvis(Long trajetId, AvisRequest request) {
        Trajet trajet = trajetService.getTrajetEntiteParId(trajetId);
        Utilisateur auteur = utilisateurCourantService.getUtilisateurConnecte();

        // Le trajet doit etre passe pour pouvoir etre note
        if (trajet.getDateHeureDepart().isAfter(LocalDateTime.now())) {
            throw new ConflitMetierException("Vous ne pouvez noter un conducteur qu'apres la date du trajet");
        }

        // Seul un passager ayant une reservation confirmee sur ce trajet peut noter
        boolean aReserve = reservationRepository.findByTrajetId(trajetId).stream()
                .anyMatch(r -> r.getPassager().getId().equals(auteur.getId())
                        && r.getStatut() == StatutReservation.CONFIRMEE);

        if (!aReserve) {
            throw new AccesRefuseException("Seul un passager ayant reserve ce trajet peut noter le conducteur");
        }

        Avis avis = new Avis(trajet, auteur, trajet.getConducteur(), request.note(), request.commentaire());
        return AvisDTO.fromEntity(avisRepository.save(avis));
    }

    public List<AvisDTO> getAvisDuConducteur(Long conducteurId) {
        return avisRepository.findByConducteurId(conducteurId).stream()
                .map(AvisDTO::fromEntity)
                .toList();
    }

    public double getNoteMoyenneConducteur(Long conducteurId) {
        Double moyenne = avisRepository.moyenneNoteConducteur(conducteurId);
        return moyenne == null ? 0.0 : Math.round(moyenne * 10.0) / 10.0;
    }
}
