package com.epfafrica.covoit.controller;

import com.epfafrica.covoit.dto.AuthResponse;
import com.epfafrica.covoit.dto.LoginRequest;
import com.epfafrica.covoit.dto.RegisterRequest;
import com.epfafrica.covoit.dto.UtilisateurDTO;
import com.epfafrica.covoit.entity.Utilisateur;
import com.epfafrica.covoit.service.AuthService;
import com.epfafrica.covoit.service.UtilisateurCourantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentification", description = "Inscription, connexion et profil de l'utilisateur courant")
public class AuthController {

    private final AuthService authService;
    private final UtilisateurCourantService utilisateurCourantService;

    @PostMapping("/register")
    @Operation(summary = "Creer un compte ETUDIANT")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    @Operation(summary = "Se connecter et obtenir un jeton JWT")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/moi")
    @Operation(summary = "Profil de l'utilisateur connecte")
    public ResponseEntity<UtilisateurDTO> moi() {
        Utilisateur courant = utilisateurCourantService.getUtilisateurConnecte();
        return ResponseEntity.ok(UtilisateurDTO.fromEntity(courant));
    }
}
