package com.poulina.service.service.impl;

import com.poulina.dto.RoleDto;
import com.poulina.enums.Roles;
import com.poulina.model.Role;
import com.poulina.repository.RoleRepository;
import com.poulina.service.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    @Override
    public List<RoleDto> getAllRoles() {
        // Exclut le rôle ADMIN si nécessaire
        List<Roles> excludedRoles = List.of(Roles.ADMIN);

        return roleRepository.findRolesByAuthorityNotIn(excludedRoles)
                .stream()
                .map(role -> new RoleDto(role.getId(), role.getAuthorityEnum().getRole()))
                .toList();
    }
}
