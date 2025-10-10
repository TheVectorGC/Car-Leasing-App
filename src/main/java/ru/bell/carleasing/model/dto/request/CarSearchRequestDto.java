package ru.bell.carleasing.model.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record CarSearchRequestDto(
    String brand,
    String model,
    @Min(value = 2000, message = "Release year must be >= 2000")
    @Max(value = 2025, message = "Release year must be <= 2025")
    Integer releaseYear
) {}
