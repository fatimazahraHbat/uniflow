package com.universite.gestion.dto;

import jakarta.validation.constraints.NotNull;

public record InscriptionRequest(

        @NotNull(message = "L'identifiant de l'étudiant est obligatoire")
        Long etudiantId,

        @NotNull(message = "L'identifiant de la formation est obligatoire")
        Long formationId) {
}