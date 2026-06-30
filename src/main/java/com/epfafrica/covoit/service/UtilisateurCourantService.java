package com.epfafrica.covoit.service;

import com.epfafrica.covoit.entity.Utilisateur;
import com.epfafrica.covoit.exception.RessourceNonTrouveeException;
import com.epfafrica.covoit.repository.UtilisateurRepository;
import com.epfafrica.covoit.security.UtilisateurPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UtilisateurCourantService {

    private final UtilisateurRepository utilisateurRepository;

    /**
     * Recupere l'entite Utilisateur correspondant a l'utilisateur actuellement authentifie
     * (extrait du contexte de securite peuple par le JwtAuthenticationFilter).
     */
    public Utilisateur getUtilisateurConnecte() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UtilisateurPrincipal principal = (UtilisateurPrincipal) authentication.getPrincipal();
        return utilisateurRepository.findById(principal.getId())
                .orElseThrow(() -> new RessourceNonTrouveeException("Utilisateur connecte introuvable"));
    }
}
