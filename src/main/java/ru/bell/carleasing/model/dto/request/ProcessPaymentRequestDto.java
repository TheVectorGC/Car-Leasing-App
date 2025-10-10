package ru.bell.carleasing.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

@Schema(description = "Request DTO for processing a payment.")
public record ProcessPaymentRequestDto(
    @NotNull(message = "Leasing contract ID can't be null.")
    @Schema(description = "Unique identifier of the leasing contract.", example = "229afb90-d1d5-492b-9114-d21f9901daa9")
    UUID leasingContractId,
    @DecimalMin(value = "0.0", message = "Amount can't be negative")
    @Schema(description = "Payment amount. Must be non-negative.", example = "700.00")
    BigDecimal amount
) {}
