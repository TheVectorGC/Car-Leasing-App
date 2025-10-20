package ru.bell.carleasing.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response DTO containing JWT token")
public record AuthResponseDto(
    @Schema(description = "JWT access token")
    String accessToken,

    @Schema(description = "Token type", example = "Bearer")
    String tokenType
) {}
