package com.epfafrica.covoit.service;

import com.epfafrica.covoit.dto.ReservationDTO;
import com.epfafrica.covoit.dto.ReservationRequest;
import com.epfafrica.covoit.entity.Reservation;
import com.epfafrica.covoit.entity.Role;
import com.epfafrica.covoit.entity.StatutReservation;
import com.epfafrica.covoit.entity.StatutTrajet;
import com.epfafrica.covoit.entity.Trajet;
import com.epfafrica.covoit.entity.Utilisateur;
import com.epfafrica.covoit.exception.AccesRefuseException;
import com.epfafrica.covoit.exception.ConflitMetierException;
import com.epfafrica.covoit.exception.RessourceNonTrouveeException;
import com.epfafrica.covoit.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final TrajetService trajetService;
    private final UtilisateurCourantService utilisateurCourantService;

    @Transactional
    public ReservationDTO reserver(Long trajetId, ReservationRequest request) {
        Trajet trajet = trajetService.getTrajetEntiteParId(trajetId);
        Utilisateur passager = utilisateurCourantService.getUtilisateurConnecte();

        // Regle : on ne peut pas reserver son propre trajet
        if (trajet.getConducteur().getId().equals(passager.getId())) {
            throw new ConflitMetierException("Vous ne pouvez pas reserver votre propre trajet");
        }

        // Regle : on ne peut pas reserver un trajet COMPLET, ANNULE ou deja passe
        if (trajet.getStatut() == StatutTrajet.ANNULE) {
            throw new ConflitMetierException("Ce trajet a ete annule, reservation impossible");
        }
        if (trajet.getStatut() == StatutTrajet.COMPLET) {
            throw new ConflitMetierException("Ce trajet est complet, reservation impossible");
        }
        if (trajet.getDateHeureDepart().isBefore(LocalDateTime.now())) {
            throw new ConflitMetierException("Ce trajet est deja passe, reservation impossible");
        }

        // Regle : pas de double reservation CONFIRMEE sur le meme trajet
        reservationRepository.findByTrajetIdAndPassagerIdAndStatut(trajetId, passager.getId(), StatutReservation.CONFIRMEE)
                .ifPresent(r -> {
                    throw new ConflitMetierException("Vous avez deja une reservation confirmee sur ce trajet");
                });

        // Regle : nombre de places demande <= places disponibles
        if (request.nbPlaces() > trajet.getPlacesDisponibles()) {
            throw new ConflitMetierException(
                    "Places insuffisantes : " + trajet.getPlacesDisponibles() + " place(s) disponible(s), " +
                            request.nbPlaces() + " demandee(s)");
        }

        Reservation reservation = new Reservation(trajet, passager, request.nbPlaces());
        reservationRepository.save(reservation);

        // Decremente les places disponibles, passe COMPLET si necessaire
        trajet.setPlacesDisponibles(trajet.getPlacesDisponibles() - request.nbPlaces());
        if (trajet.getPlacesDisponibles() == 0) {
            trajet.setStatut(StatutTrajet.COMPLET);
        }

        return ReservationDTO.fromEntity(reservation);
    }

    public List<ReservationDTO> getMesReservations() {
        Utilisateur courant = utilisateurCourantService.getUtilisateurConnecte();
        return reservationRepository.findByPassagerId(courant.getId()).stream()
                .map(ReservationDTO::fromEntity)
                .toList();
    }

    @Transactional
    public void annulerReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RessourceNonTrouveeException("Reservation introuvable avec l'id : " + reservationId));

        Utilisateur courant = utilisateurCourantService.getUtilisateurConnecte();

        boolean estProprietaire = reservation.getPassager().getId().equals(courant.getId());
        boolean estAdmin = courant.getRole() == Role.ADMIN;

        if (!estProprietaire && !estAdmin) {
            throw new AccesRefuseException("Seul le passager proprietaire de cette reservation (ou un admin) peut l'annuler");
        }

        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            throw new ConflitMetierException("Cette reservation est deja annulee");
        }

        reservation.setStatut(StatutReservation.ANNULEE);

        // Restitue les places ; si le trajet etait COMPLET, il repasse OUVERT
        Trajet trajet = reservation.getTrajet();
        trajet.setPlacesDisponibles(trajet.getPlacesDisponibles() + reservation.getNbPlaces());
        if (trajet.getStatut() == StatutTrajet.COMPLET) {
            trajet.setStatut(StatutTrajet.OUVERT);
        }
    }
}
