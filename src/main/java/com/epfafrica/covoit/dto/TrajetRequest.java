package com.epfafrica.covoit.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDateTime;

public record TrajetRequest(
        @NotBlank(message = "La ville de depart est obligatoire") String villeDepart,
        @NotBlank(message = "La ville d'arrivee est obligatoire") String villeArrivee,
        @NotNull(message = "La date de depart est obligatoire")
        @Future(message = "La date de depart doit etre dans le futur") LocalDateTime dateHeureDepart,
        @Min(value = 1, message = "Il faut au moins 1 place") int placesTotal,
        @PositiveOrZero(message = "Le prix doit etre positif ou nul") double prixParPlace
) {
}
