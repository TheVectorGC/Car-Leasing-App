package ru.bell.carleasing.model.dto.response;

import java.util.UUID;

public record ClientResponseDto(
    UUID clientId,
    String fullName,
    String passportNumber,
    String phoneNumber
) {}
