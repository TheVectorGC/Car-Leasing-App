package ru.bell.carleasing.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(description = "Response DTO representing a client in the system.")
public record ClientDto(
    @Schema(description = "Unique identifier of the client.", example = "d96a1443-62cf-4554-b736-46962c298f68")
    UUID clientId,
    @Schema(description = "Full name of the client.", example = "Ivan Ivanov")
    String fullName,
    @Schema(description = "Passport number of the client.", example = "1234 567890")
    String passportNumber,
    @Schema(description = "Phone number of the client.", example = "+79123456789")
    String phoneNumber
) {}
