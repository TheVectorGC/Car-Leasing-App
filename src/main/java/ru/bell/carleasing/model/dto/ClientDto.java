package ru.bell.carleasing.model.dto;

import java.util.UUID;

public record ClientDto(
    UUID clientId,
    String fullName,
    String passportNumber,
    String phoneNumber
) {}
