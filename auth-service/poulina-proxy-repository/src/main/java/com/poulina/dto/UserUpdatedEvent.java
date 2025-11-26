package com.poulina.dto;

public record UserUpdatedEvent(Long userId, String fullName, String email) {}
