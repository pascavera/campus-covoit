package com.epfafrica.covoit.service;

import com.epfafrica.covoit.dto.ReservationDTO;
import com.epfafrica.covoit.dto.TrajetDTO;
import com.epfafrica.covoit.dto.TrajetRequest;
import com.epfafrica.covoit.entity.Reservation;
import com.epfafrica.covoit.entity.Role;
import com.epfafrica.covoit.entity.StatutReservation;
import com.epfafrica.covoit.entity.StatutTrajet;
import com.epfafrica.covoit.entity.Trajet;
import com.epfafrica.covoit.entity.Utilisateur;
import com.epfafrica.covoit.exception.AccesRefuseException;
import com.epfafrica.covoit.exception.ConflitMetierException;
import com.epfafrica.covoit.exception.RessourceNonTrouveeException;
import com.epfafrica.covoit.repository.TrajetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class TrajetService {

    private final TrajetRepository trajetRepository;
    private final UtilisateurCourantService utilisateurCourantService;

    @Transactional
    public TrajetDTO creerTrajet(TrajetRequest request) {
        Utilisateur conducteur = utilisateurCourantService.getUtilisateurConnecte();

        Trajet trajet = new Trajet(
                request.villeDepart(),
                request.villeArrivee(),
                request.dateHeureDepart(),
                request.placesTotal(),
                request.prixParPlace(),
                conducteur
        );

        return TrajetDTO.fromEntity(trajetRepository.save(trajet));
    }

    public Page<TrajetDTO> rechercherTrajets(String depart, String arrivee, LocalDate date, Pageable pageable) {
        return trajetRepository.rechercherTrajets(depart, arrivee, date, pageable)
                .map(TrajetDTO::fromEntity);
    }

    public TrajetDTO getTrajetParId(Long id) {
        return TrajetDTO.fromEntity(getTrajetEntiteParId(id));
    }

    public Trajet getTrajetEntiteParId(Long id) {
        return trajetRepository.findById(id)
                .orElseThrow(() -> new RessourceNonTrouveeException("Trajet introuvable avec l'id : " + id));
    }

    @Transactional
    public TrajetDTO modifierTrajet(Long id, TrajetRequest request) {
        Trajet trajet = getTrajetEntiteParId(id);
        Utilisateur courant = utilisateurCourantService.getUtilisateurConnecte();

        verifierProprietaireOuAdmin(trajet, courant, "modifier ce trajet");

        trajet.setVilleDepart(request.villeDepart());
        trajet.setVilleArrivee(request.villeArrivee());
        trajet.setDateHeureDepart(request.dateHeureDepart());
        trajet.setPrixParPlace(request.prixParPlace());

        // Ajustement du nombre de places : on ne peut pas descendre sous le nombre de places deja reservees
        int placesReservees = trajet.getPlacesTotal() - trajet.getPlacesDisponibles();
        if (request.placesTotal() < placesReservees) {
            throw new ConflitMetierException(
                    "Impossible de reduire le nombre de places sous le nombre de places deja reservees (" + placesReservees + ")");
        }
        trajet.setPlacesDisponibles(request.placesTotal() - placesReservees);
        trajet.setPlacesTotal(request.placesTotal());

        // Si le trajet etait COMPLET et qu'on a augmente les places, il repasse OUVERT
        if (trajet.getStatut() == StatutTrajet.COMPLET && trajet.getPlacesDisponibles() > 0) {
            trajet.setStatut(StatutTrajet.OUVERT);
        }

        return TrajetDTO.fromEntity(trajet);
    }

    @Transactional
    public void annulerTrajet(Long id) {
        Trajet trajet = getTrajetEntiteParId(id);
        Utilisateur courant = utilisateurCourantService.getUtilisateurConnecte();

        verifierProprietaireOuAdmin(trajet, courant, "annuler ce trajet");

        trajet.setStatut(StatutTrajet.ANNULE);

        // Annule en cascade toutes les reservations confirmees de ce trajet
        for (Reservation reservation : trajet.getReservations()) {
            if (reservation.getStatut() == StatutReservation.CONFIRMEE) {
                reservation.setStatut(StatutReservation.ANNULEE);
            }
        }
    }

    public java.util.List<ReservationDTO> getReservationsDuTrajet(Long trajetId) {
        Trajet trajet = getTrajetEntiteParId(trajetId);
        Utilisateur courant = utilisateurCourantService.getUtilisateurConnecte();

        boolean estConducteur = trajet.getConducteur().getId().equals(courant.getId());
        boolean estAdmin = courant.getRole() == Role.ADMIN;

        if (!estConducteur && !estAdmin) {
            throw new AccesRefuseException("Seul le conducteur du trajet (ou un admin) peut consulter ses passagers");
        }

        return trajet.getReservations().stream()
                .map(ReservationDTO::fromEntity)
                .toList();
    }

    private void verifierProprietaireOuAdmin(Trajet trajet, Utilisateur courant, String action) {
        boolean estProprietaire = trajet.getConducteur().getId().equals(courant.getId());
        boolean estAdmin = courant.getRole() == Role.ADMIN;

        if (!estProprietaire && !estAdmin) {
            throw new AccesRefuseException("Seul le conducteur de ce trajet (ou un admin) peut " + action);
        }
    }
}
