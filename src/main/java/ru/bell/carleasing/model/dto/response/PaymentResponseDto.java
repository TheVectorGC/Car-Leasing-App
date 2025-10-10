package ru.bell.carleasing.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import ru.bell.carleasing.model.entity.PaymentId;
import ru.bell.carleasing.model.enumeration.PaymentStatus;

@Schema(description = "Response DTO representing a payment in the system.")
public record PaymentResponseDto(
    @Schema(description = "Composite identifier of the payment.")
    PaymentId paymentId,
    @Schema(description = "Amount of the payment.", example = "700.00")
    BigDecimal amount,
    @Schema(description = "Current status of the payment.", example = "UNPAID")
    PaymentStatus status
) {}
