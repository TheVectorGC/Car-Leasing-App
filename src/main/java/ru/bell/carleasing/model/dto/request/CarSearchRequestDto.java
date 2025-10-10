package ru.bell.carleasing.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Schema(description = "Request DTO for searching cars with optional filters.")
public record CarSearchRequestDto(
    @Schema(description = "Brand of the car to filter by.", example = "Lada", nullable = true)
    String brand,
    @Schema(description = "Model of the car to filter by.", example = "Vesta", nullable = true)
    String model,
    @Min(value = 2000, message = "Release year must be >= 2000")
    @Max(value = 2025, message = "Release year must be <= 2025")
    @Schema(description = "Release year of the car to filter by. Must be between 2000 and 2025.", example = "2020", nullable = true)
    Integer releaseYear
) {}
