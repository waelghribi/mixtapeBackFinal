package com.poulina.enums;

import com.poulina.exception.RolesEnumNotFoundException;
import lombok.Getter;

@Getter
public enum Roles {

    VISITEUR("Visiteur"),
    ADMIN("Administrateur"),
    ARTISTE("Artiste");

    private final String role;

    Roles(String role) {
        this.role = role;
    }

    public String getRole() {
        return role;
    }

    public static Roles fromString(String roleName) {
        for (Roles r : Roles.values()) {
            if (r.getRole().equalsIgnoreCase(roleName) || r.name().equalsIgnoreCase(roleName)) {
                return r;
            }
        }
        throw new IllegalArgumentException("No enum constant with role name " + roleName);
    }
}
