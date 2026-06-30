package com.epfafrica.covoit.controller;

import com.epfafrica.covoit.dto.StatsAdminDTO;
import com.epfafrica.covoit.dto.UtilisateurDTO;
import com.epfafrica.covoit.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Administration", description = "Reserve au role ADMIN : moderation des comptes et statistiques")
@PreAuthorize("hasRole('ADMIN')") // securite par methode (bonus), en plus de la regle d'URL dans SecurityConfig
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/utilisateurs")
    @Operation(summary = "Liste de tous les comptes (ADMIN)")
    public ResponseEntity<List<UtilisateurDTO>> getUtilisateurs() {
        return ResponseEntity.ok(adminService.getTousLesUtilisateurs());
    }

    @DeleteMapping("/utilisateurs/{id}")
    @Operation(summary = "Supprimer un compte (ADMIN)")
    public ResponseEntity<Void> supprimerUtilisateur(@PathVariable Long id) {
        adminService.supprimerUtilisateur(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats")
    @Operation(summary = "Statistiques de la plateforme (bonus)")
    public ResponseEntity<StatsAdminDTO> getStatistiques() {
        return ResponseEntity.ok(adminService.getStatistiques());
    }
}
