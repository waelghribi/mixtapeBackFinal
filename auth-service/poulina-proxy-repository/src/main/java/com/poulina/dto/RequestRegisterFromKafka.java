package com.poulina.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import java.util.List;

public record RequestRegisterFromKafka(

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Email invalide")
        String email,

        @NotBlank(message = "Le mot de passe est obligatoire")
        String password,

        @NotBlank(message = "Le nom complet est obligatoire")
        String fullName,

        List<Long> rolesIds,  // liste des IDs des rôles

        long responsibleId

) {}

