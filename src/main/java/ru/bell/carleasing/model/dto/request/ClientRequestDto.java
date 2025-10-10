package ru.bell.carleasing.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import ru.bell.carleasing.util.validation.annotation.ValidPassport;
import ru.bell.carleasing.util.validation.annotation.ValidPhone;

@Schema(description = "Request DTO for creating a new client.")
public record ClientRequestDto(
    @NotBlank(message = "Full name can't be empty.")
    @Schema(description = "Full name of the client.", example = "Ivan Ivanov")
    String fullName,
    @ValidPassport
    @NotBlank(message = "Passport can't be empty.")
    @Schema(description = "Passport number in format 0000 000000 or 0000000000.", examples = {"1234 567890", "1234567890"})
    String passportNumber,
    @ValidPhone
    @NotBlank(message = "Phone number can't be empty.")
    @Schema(description = "Phone number of the client.", example = "+79123456789")
    String phoneNumber
) {}
