package ru.bell.carleasing.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import ru.bell.carleasing.model.dto.response.PaymentResponseDto;
import ru.bell.carleasing.model.entity.PaymentEntity;

public interface PaymentService {
    void savePayment(PaymentEntity paymentEntity);
    List<PaymentResponseDto> getPaymentsByLeasingContractId(UUID leasingContractId);
    void generateAndSavePayments(
        UUID leasingContractId,
        int termMonths,
        BigDecimal initialPayment,
        double interestRate,
        BigDecimal price);
}
