package com.poulina.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

public record UpdateUserDto(@NotBlank String fullName, @Email String username, String phone ) {}

