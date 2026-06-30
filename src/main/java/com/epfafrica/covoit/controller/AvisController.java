package com.epfafrica.covoit.controller;

import com.epfafrica.covoit.dto.AvisDTO;
import com.epfafrica.covoit.dto.AvisRequest;
import com.epfafrica.covoit.service.AvisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@Tag(name = "Avis (bonus)", description = "Notation des conducteurs apres un trajet")
public class AvisController {

    private final AvisService avisService;

    @PostMapping("/api/trajets/{id}/avis")
    @Operation(summary = "Laisser un avis sur le conducteur d'un trajet termine")
    public ResponseEntity<AvisDTO> laisserAvis(@PathVariable("id") Long trajetId, @Valid @RequestBody AvisRequest request) {
        AvisDTO avis = avisService.laisserAvis(trajetId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(avis);
    }

    @GetMapping("/api/conducteurs/{id}/avis")
    @Operation(summary = "Liste des avis d'un conducteur")
    public ResponseEntity<List<AvisDTO>> getAvisConducteur(@PathVariable("id") Long conducteurId) {
        return ResponseEntity.ok(avisService.getAvisDuConducteur(conducteurId));
    }

    @GetMapping("/api/conducteurs/{id}/note-moyenne")
    @Operation(summary = "Note moyenne d'un conducteur")
    public ResponseEntity<Map<String, Object>> getNoteMoyenne(@PathVariable("id") Long conducteurId) {
        double moyenne = avisService.getNoteMoyenneConducteur(conducteurId);
        return ResponseEntity.ok(Map.of("conducteurId", conducteurId, "noteMoyenne", moyenne));
    }
}
