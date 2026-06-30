package com.epfafrica.covoit.controller;

import com.epfafrica.covoit.dto.ReservationDTO;
import com.epfafrica.covoit.dto.TrajetDTO;
import com.epfafrica.covoit.dto.TrajetRequest;
import com.epfafrica.covoit.service.TrajetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/trajets")
@RequiredArgsConstructor
@Tag(name = "Trajets", description = "Proposer, rechercher, modifier et annuler des trajets")
public class TrajetController {

    private final TrajetService trajetService;

    @GetMapping
    @Operation(summary = "Liste des trajets avec filtres optionnels et pagination (acces public)")
    public ResponseEntity<Page<TrajetDTO>> rechercherTrajets(
            @RequestParam(required = false) String depart,
            @RequestParam(required = false) String arrivee,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int taille,
            @RequestParam(defaultValue = "dateHeureDepart") String tri
    ) {
        Pageable pageable = PageRequest.of(page, taille, Sort.by(tri).ascending());
        return ResponseEntity.ok(trajetService.rechercherTrajets(depart, arrivee, date, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detail d'un trajet (acces public)")
    public ResponseEntity<TrajetDTO> getTrajet(@PathVariable Long id) {
        return ResponseEntity.ok(trajetService.getTrajetParId(id));
    }

    @PostMapping
    @Operation(summary = "Creer un trajet (l'utilisateur connecte devient le conducteur)")
    public ResponseEntity<TrajetDTO> creerTrajet(@Valid @RequestBody TrajetRequest request) {
        TrajetDTO cree = trajetService.creerTrajet(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(cree);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier son propre trajet (conducteur ou admin)")
    public ResponseEntity<TrajetDTO> modifierTrajet(@PathVariable Long id, @Valid @RequestBody TrajetRequest request) {
        return ResponseEntity.ok(trajetService.modifierTrajet(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Annuler un trajet (conducteur ou admin) : passe le statut a ANNULE")
    public ResponseEntity<Void> annulerTrajet(@PathVariable Long id) {
        trajetService.annulerTrajet(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/reservations")
    @Operation(summary = "Voir les passagers d'un trajet (conducteur uniquement)")
    public ResponseEntity<List<ReservationDTO>> getReservationsDuTrajet(@PathVariable Long id) {
        return ResponseEntity.ok(trajetService.getReservationsDuTrajet(id));
    }
}
