package com.epfafrica.covoit.controller;

import com.epfafrica.covoit.dto.ReservationDTO;
import com.epfafrica.covoit.dto.ReservationRequest;
import com.epfafrica.covoit.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Reservations", description = "Reserver des places et gerer ses reservations")
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping("/api/trajets/{id}/reservations")
    @Operation(summary = "Reserver n places sur un trajet")
    public ResponseEntity<ReservationDTO> reserver(@PathVariable("id") Long trajetId,
                                                     @Valid @RequestBody ReservationRequest request) {
        ReservationDTO reservation = reservationService.reserver(trajetId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(reservation);
    }

    @GetMapping("/api/mes-reservations")
    @Operation(summary = "Mes reservations (utilisateur connecte)")
    public ResponseEntity<List<ReservationDTO>> getMesReservations() {
        return ResponseEntity.ok(reservationService.getMesReservations());
    }

    @DeleteMapping("/api/reservations/{id}")
    @Operation(summary = "Annuler une reservation (passager proprietaire ou admin), libere les places")
    public ResponseEntity<Void> annulerReservation(@PathVariable Long id) {
        reservationService.annulerReservation(id);
        return ResponseEntity.noContent().build();
    }
}
