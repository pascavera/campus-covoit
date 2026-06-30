package com.epfafrica.covoit.service;

import com.epfafrica.covoit.dto.AuthResponse;
import com.epfafrica.covoit.dto.LoginRequest;
import com.epfafrica.covoit.dto.RegisterRequest;
import com.epfafrica.covoit.entity.Role;
import com.epfafrica.covoit.entity.Utilisateur;
import com.epfafrica.covoit.exception.RequeteInvalideException;
import com.epfafrica.covoit.repository.UtilisateurRepository;
import com.epfafrica.covoit.security.JwtUtil;
import com.epfafrica.covoit.security.UtilisateurPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (utilisateurRepository.existsByUsername(request.username())) {
            throw new RequeteInvalideException("Ce nom d'utilisateur est deja pris : " + request.username());
        }
        if (utilisateurRepository.existsByEmail(request.email())) {
            throw new RequeteInvalideException("Cet email est deja utilise : " + request.email());
        }

        Utilisateur utilisateur = new Utilisateur(
                request.username(),
                passwordEncoder.encode(request.password()),
                request.nom(),
                request.prenom(),
                request.email(),
                Role.ETUDIANT // l'inscription publique cree toujours un compte ETUDIANT
        );

        Utilisateur sauvegarde = utilisateurRepository.save(utilisateur);

        String token = jwtUtil.genererToken(new UtilisateurPrincipal(sauvegarde));
        return new AuthResponse(token, sauvegarde.getId(), sauvegarde.getUsername(), sauvegarde.getRole().name());
    }

    public AuthResponse login(LoginRequest request) {
        // declenche une BadCredentialsException (geree globalement -> 401) si invalide
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        Utilisateur utilisateur = utilisateurRepository.findByUsername(request.username())
                .orElseThrow(() -> new RequeteInvalideException("Utilisateur introuvable"));

        String token = jwtUtil.genererToken(new UtilisateurPrincipal(utilisateur));
        return new AuthResponse(token, utilisateur.getId(), utilisateur.getUsername(), utilisateur.getRole().name());
    }
}
