package com.poulina.init;

import com.poulina.enums.Roles;
import com.poulina.model.Role;
import com.poulina.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoleInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) {
        for (Roles r : Roles.values()) {
            if (!roleRepository.existsById((long) (r.ordinal() + 1))) {
                Role role = new Role((long) (r.ordinal() + 1), r);
                roleRepository.save(role);
                System.out.println("Role initialized: " + r.name());
            }
        }
    }
}

