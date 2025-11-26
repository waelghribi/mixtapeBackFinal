package com.poulina.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

public record CreateUserRequest(

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Email invalide")
        String email,

        @NotBlank(message = "Le nom complet est obligatoire")
        String nom,

        @NotBlank(message = "Le mot de passe est obligatoire")
        String motDePasse,

        @NotBlank(message = "La confirmation du mot de passe est obligatoire")
        String reMotDePasse,



        List<Long> rolesIds

) {
    public CreateUserRequest {
        if (rolesIds == null) {
            rolesIds = new ArrayList<>();
        }
    }
}

