package com.poulina.mapper;

import com.poulina.dto.ListUserDto;
import com.poulina.model.User;
import org.springframework.stereotype.Component;

@Component
public class ListUserMapper {

    public ListUserDto mapToDto(User user) {
        // Récupère le premier rôle s'il existe, sinon "VISITEUR" par défaut
        String role = user.getRoles() != null && !user.getRoles().isEmpty()
                ? user.getRoles().get(0).getAuthorityEnum().name() // ou .getRole() si tu veux le libellé
                : "VISITEUR";

        return new ListUserDto(
                user.getId(),
                user.getEmail(),  // avant c'était username
                user.getNom(),    // avant c'était fullName
                role
        );
    }
}

