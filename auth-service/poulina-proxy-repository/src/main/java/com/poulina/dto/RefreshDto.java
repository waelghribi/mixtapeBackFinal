package com.poulina.dto;

import javax.validation.constraints.NotNull;


public record RefreshDto(@NotNull String refreshToken) {
}
