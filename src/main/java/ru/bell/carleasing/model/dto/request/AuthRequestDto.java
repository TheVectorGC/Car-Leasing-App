package ru.bell.carleasing.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request DTO for user authentication")
public record AuthRequestDto(
    @NotBlank(message = "Username is mandatory")
    @Schema(description = "Username for authentication", example = "admin")
    String username,

    @NotBlank(message = "Password is mandatory")
    @Schema(description = "Password for authentication", example = "adminPassword123")
    String password
) {}
