package ru.bell.carleasing.model.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record ProcessPaymentRequestDto(
    @NotNull(message = "Leasing contract ID can't be null.")
    UUID leasingContractId,
    @DecimalMin(value = "0.0", message = "Amount can't be negative")
    BigDecimal amount
) {}
