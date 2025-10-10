package ru.bell.carleasing.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import ru.bell.carleasing.util.validation.annotation.ValidVin;

@Schema(description = "Request DTO for creating a new car.")
public record CarRequestDto(
    @ValidVin
    @NotBlank(message = "VIN can't be empty.")
    @Schema(description = "Vehicle Identification Number. Must be unique and valid.", example = "ABCDE345678901234")
    String vin,
    @NotBlank(message = "Brand can't be empty")
    @Schema(description = "Brand of the car.", example = "Lada")
    String brand,
    @NotBlank(message = "Model can't be empty")
    @Schema(description = "Model of the car.", example = "Vesta")
    String model,
    @Min(value = 2000, message = "Release year must be >= 2000 and <= 2025")
    @Max(value = 2025, message = "Release year must be >= 2000 and <= 2025")
    @Schema(description = "Release year of the car. Must be between 2000 and 2025.", example = "2020")
    int releaseYear,
    @DecimalMin(value = "0.0", message = "Price can't be negative")
    @Schema(description = "Price of the car. Must be non-negative.", example = "25000.00")
    BigDecimal price
) {}