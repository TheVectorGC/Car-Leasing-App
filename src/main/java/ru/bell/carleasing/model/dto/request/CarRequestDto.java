package ru.bell.carleasing.model.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import ru.bell.carleasing.util.validation.annotation.ValidVin;

public record CarRequestDto(
    @ValidVin
    @NotBlank(message = "VIN can't be empty.")
    String vin,
    @NotBlank(message = "Brand can't be empty")
    String brand,
    @NotBlank(message = "Model can't be empty")
    String model,
    @Min(value = 2000, message = "Release year must be >= 2000 and <= 2025")
    @Max(value = 2025, message = "Release year must be >= 2000 and <= 2025")
    int releaseYear,
    @DecimalMin(value = "0.0", message = "Price can't be negative")
    BigDecimal price
) {}