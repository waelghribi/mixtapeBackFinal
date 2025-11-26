package com.poulina.mapper;

import com.poulina.dto.CreateUserRequest;
import com.poulina.model.Role;
import com.poulina.model.User;
import com.poulina.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class UserEditMapper {

    private final RoleRepository roleRepository;

    public User create(CreateUserRequest request) {

        User user = new User();
        user.setEmail(request.email());
        user.setMotDePasse(request.motDePasse());
        user.setNom(request.nom());


        // Charger les rôles depuis la base
        List<Role> roles = roleRepository.findAllById(request.rolesIds());
        user.setRoles(roles);

        return user;
    }
}

