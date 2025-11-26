package com.poulina.dto;

import javax.validation.constraints.NotNull;

public record AuthRequest(@NotNull String email, @NotNull String motDePasse) {
}
