package ru.bell.carleasing.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.bell.carleasing.util.validation.annotation.ValidPassport;

@Schema(description = "Request DTO for searching clients with optional filters.")
public record ClientSearchRequestDto(
    @Schema(description = "Full name of the client to filter by.", example = "Ivan Ivanov", nullable = true)
    String fullName,
    @ValidPassport
    @Schema(description = "Passport number to filter by.", examples = {"1234 567890", "1234567890"}, nullable = true)
    String passportNumber
) {}
