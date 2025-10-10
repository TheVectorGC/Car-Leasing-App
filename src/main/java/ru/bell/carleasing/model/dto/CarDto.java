package ru.bell.carleasing.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import ru.bell.carleasing.model.enumeration.CarStatus;

@Schema(description = "Response DTO representing a car in the system.")
public record CarDto(
    @Schema(description = "Vehicle Identification Number.", example = "ABCDE345678901234")
    String vin,
    @Schema(description = "Brand of the car.", example = "Lada")
    String brand,
    @Schema(description = "Model of the car.", example = "Vesta")
    String model,
    @Schema(description = "Release year of the car.", example = "2020")
    int releaseYear,
    @Schema(description = "Price of the car.", example = "25000.00")
    BigDecimal price,
    @Schema(description = "Current status of the car.", example = "AVAILABLE")
    CarStatus status
) {}
