package ru.bell.carleasing.model.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;
import ru.bell.carleasing.util.validation.annotation.ValidVin;

public record LeasingContractRequestDto(
    @NotNull(message = "Client ID can't be empty.")
    UUID clientId,

    @ValidVin
    @NotBlank(message = "Car VIN can't be empty.")
    String carVin,

    @Min(value = 1, message = "Term months must be positive..")
    int termMonths,

    @DecimalMin(value = "0.0", message = "Initial payment can't be negative.")
    BigDecimal initialPayment,

    @Min(value = 0, message = "Interest rate can't be negative.")
    double interestRate
) {}

