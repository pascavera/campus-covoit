package com.epfafrica.covoit.dto;

import jakarta.validation.constraints.Min;

public record ReservationRequest(
        @Min(value = 1, message = "Il faut reserver au moins 1 place") int nbPlaces
) {
}
