package ru.bell.carleasing.model.dto.response;

import java.math.BigDecimal;
import ru.bell.carleasing.model.entity.PaymentId;
import ru.bell.carleasing.model.enumeration.PaymentStatus;

public record PaymentResponseDto(
    PaymentId paymentId,
    BigDecimal amount,
    PaymentStatus status
) {}
