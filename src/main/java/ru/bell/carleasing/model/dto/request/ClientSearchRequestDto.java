package ru.bell.carleasing.model.dto.request;

import ru.bell.carleasing.util.validation.annotation.ValidPassport;

public record ClientSearchRequestDto(
    String fullName,
    @ValidPassport
    String passportNumber
) {}
