package ru.bell.carleasing.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;
import ru.bell.carleasing.util.validation.annotation.ValidVin;

@Schema(description = "Request DTO for creating a new leasing contract.")
public record LeasingContractRequestDto(
    @NotNull(message = "Client ID can't be empty.")
    @Schema(description = "Unique identifier of the client.", example = "d96a1443-62cf-4554-b736-46962c298f68")
    UUID clientId,

    @ValidVin
    @NotBlank(message = "Car VIN can't be empty.")
    @Schema(description = "Vehicle Identification Number of the car.", example = "ABCDE345678901234")
    String carVin,

    @Min(value = 1, message = "Term months must be positive..")
    @Schema(description = "Term of the leasing contract in months. Must be positive.", example = "12")
    int termMonths,

    @DecimalMin(value = "0.0", message = "Initial payment can't be negative.")
    @Schema(description = "Initial payment for the leasing contract. Must be non-negative.", example = "5000.00")
    BigDecimal initialPayment,

    @Min(value = 0, message = "Interest rate can't be negative.")
    @Schema(description = "Interest rate for the leasing contract. Must be non-negative.", example = "4.4")
    double interestRate
) {}

