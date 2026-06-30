package com.epfafrica.covoit.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(
        @NotBlank(message = "Le username est obligatoire") String username,
        @NotBlank(message = "Le mot de passe est obligatoire") String password,
        @NotBlank(message = "Le nom est obligatoire") String nom,
        @NotBlank(message = "Le prenom est obligatoire") String prenom,
        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Format d'email invalide") String email
) {
}
