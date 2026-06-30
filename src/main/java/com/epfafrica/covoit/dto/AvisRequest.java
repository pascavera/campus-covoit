package com.epfafrica.covoit.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record AvisRequest(
        @Min(value = 1, message = "La note minimale est 1") @Max(value = 5, message = "La note maximale est 5") int note,
        String commentaire
) {
}
