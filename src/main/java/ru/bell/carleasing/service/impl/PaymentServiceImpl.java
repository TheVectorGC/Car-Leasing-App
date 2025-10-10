package ru.bell.carleasing.service.impl;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.carleasing.exception.LeasingContractNotFoundException;
import ru.bell.carleasing.model.dto.response.PaymentResponseDto;
import ru.bell.carleasing.model.entity.PaymentEntity;
import ru.bell.carleasing.model.entity.PaymentId;
import ru.bell.carleasing.model.enumeration.PaymentStatus;
import ru.bell.carleasing.repository.PaymentRepository;
import ru.bell.carleasing.service.PaymentService;
import java.math.RoundingMode;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final MappingService mappingService;

    @Override
    @Transactional
    public void savePayment(PaymentEntity paymentEntity) {
        paymentRepository.save(paymentEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponseDto> getPaymentsByLeasingContractId(UUID leasingContractId) {
        List<PaymentEntity> paymentEntities = paymentRepository.findByPaymentIdLeasingContractId(leasingContractId);
        if (paymentEntities.isEmpty()) {
            throw new LeasingContractNotFoundException("Leasing contract with ID '" + leasingContractId + "' not found.");
        }
        return mappingService.mapToPaymentResponseDto(paymentEntities);
    }

    @Override
    @Transactional
    public void generateAndSavePayments(
        UUID leasingContractId,
        int termMonths,
        BigDecimal initialPayment,
        double interestRate,
        BigDecimal price) {

        List<PaymentEntity> paymentEntities = generatePayments(leasingContractId, termMonths, initialPayment, interestRate, price);
        paymentRepository.saveAll(paymentEntities);
    }

    private List<PaymentEntity> generatePayments(
        UUID leasingContractId,
        int termMonths,
        BigDecimal initialPayment,
        double interestRate,
        BigDecimal price) {

        List<PaymentEntity> paymentEntities = new ArrayList<>();

        BigDecimal loanAmount = price.subtract(initialPayment);

        if (loanAmount.compareTo(BigDecimal.ZERO) <= 0) {
            for (int i = 1; i <= termMonths; i++) {
                PaymentId paymentId = new PaymentId(leasingContractId, i);
                PaymentEntity paymentEntity = new PaymentEntity(
                    paymentId,
                    BigDecimal.ZERO,
                    PaymentStatus.UNPAID
                );
                paymentEntities.add(paymentEntity);
            }
            return paymentEntities;
        }

        BigDecimal monthlyRate = BigDecimal.valueOf(interestRate)
            .divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP)
            .divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);

        BigDecimal monthlyPayment = calculateAnnuityPayment(loanAmount, monthlyRate, termMonths);
        BigDecimal remainingDebt = loanAmount;

        for (int i = 1; i <= termMonths; i++) {
            PaymentId paymentId = new PaymentId(leasingContractId, i);
            BigDecimal amount;

            if (i == termMonths) {
                BigDecimal lastInterest = remainingDebt.multiply(monthlyRate);
                amount = remainingDebt.add(lastInterest);
            }
            else {
                amount = monthlyPayment;
                BigDecimal interest = remainingDebt.multiply(monthlyRate);
                BigDecimal principal = amount.subtract(interest);
                remainingDebt = remainingDebt.subtract(principal);
            }

            PaymentEntity paymentEntity = new PaymentEntity(
                paymentId,
                amount.setScale(2, RoundingMode.HALF_UP),
                PaymentStatus.UNPAID
            );

            paymentEntities.add(paymentEntity);
        }

        return paymentEntities;
    }

    private BigDecimal calculateAnnuityPayment(BigDecimal loanAmount, BigDecimal monthlyRate, int termMonths) {
        BigDecimal numerator = monthlyRate.multiply(loanAmount);

        BigDecimal denominator = BigDecimal.ONE.subtract(
            BigDecimal.ONE.divide(BigDecimal.ONE.add(monthlyRate).pow(termMonths, MathContext.DECIMAL128), MathContext.DECIMAL128)
        );

        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }
}
