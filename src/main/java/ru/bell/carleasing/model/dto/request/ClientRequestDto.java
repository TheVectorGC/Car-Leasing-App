package ru.bell.carleasing.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import ru.bell.carleasing.util.validation.annotation.ValidPassport;
import ru.bell.carleasing.util.validation.annotation.ValidPhone;

public record ClientRequestDto(
    @NotBlank(message = "Full name can't be empty.")
    String fullName,
    @ValidPassport
    @NotBlank(message = "Passport can't be empty.")
    String passportNumber,
    @ValidPhone
    @NotBlank(message = "Phone number can't be empty.")
    String phoneNumber
) {}
