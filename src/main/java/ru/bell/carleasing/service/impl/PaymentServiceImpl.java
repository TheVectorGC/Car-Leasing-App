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
import ru.bell.carleasing.service.MappingService;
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
        log.info("Fetching payments for leasing contract ID: {}.", leasingContractId);
        List<PaymentEntity> paymentEntities = paymentRepository.findByPaymentIdLeasingContractId(leasingContractId);

        if (paymentEntities.isEmpty()) {
            log.warn("No payments found for leasing contract ID: {}.", leasingContractId);
            throw new LeasingContractNotFoundException("Leasing contract with ID '" + leasingContractId + "' not found.");
        }

        List<PaymentResponseDto> result = mappingService.mapToPaymentResponseDto(paymentEntities);
        log.info("Payments for leasing contract ID: {} retrieved: {} .", leasingContractId, result.size());

        return result;
    }

    @Override
    @Transactional
    public void generateAndSavePayments(
        UUID leasingContractId,
        int termMonths,
        BigDecimal initialPayment,
        double interestRate,
        BigDecimal price
    ) {
        log.info("Generating payment schedule for leasing contract ID: {}, term: {} months.",
            leasingContractId, termMonths);

        List<PaymentEntity> paymentEntities = generatePayments(leasingContractId, termMonths, initialPayment, interestRate, price);

        paymentRepository.saveAll(paymentEntities);
        log.info("Successfully generated and saved payments for leasing contract ID: {}.", leasingContractId);
    }

    private List<PaymentEntity> generatePayments(
        UUID leasingContractId,
        int termMonths,
        BigDecimal initialPayment,
        double interestRate,
        BigDecimal price
    ) {
        List<PaymentEntity> paymentEntities = new ArrayList<>();
        BigDecimal loanAmount = price.subtract(initialPayment);

        if (loanAmount.compareTo(BigDecimal.ZERO) <= 0) {
            log.info("Loan amount is zero or negative, creating zero-amount payments.");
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

        BigDecimal exactMonthlyPayment = calculateAnnuityPayment(loanAmount, monthlyRate, termMonths);

        BigDecimal roundedMonthlyPayment = exactMonthlyPayment.setScale(2, RoundingMode.UP);

        BigDecimal remainingDebt = loanAmount;
        BigDecimal totalOverpayment = BigDecimal.ZERO;

        for (int i = 1; i <= termMonths; i++) {
            PaymentId paymentId = new PaymentId(leasingContractId, i);
            BigDecimal amount;

            if (i < termMonths) {
                amount = roundedMonthlyPayment;
                BigDecimal interest = remainingDebt.multiply(monthlyRate).setScale(10, RoundingMode.HALF_UP);
                BigDecimal principal = amount.subtract(interest);
                remainingDebt = remainingDebt.subtract(principal);
                totalOverpayment = totalOverpayment.add(roundedMonthlyPayment.subtract(exactMonthlyPayment));
            }
            else {
                BigDecimal lastInterest = remainingDebt.multiply(monthlyRate).setScale(10, RoundingMode.HALF_UP);
                BigDecimal exactLastPayment = remainingDebt.add(lastInterest);

                amount = exactLastPayment.subtract(totalOverpayment).setScale(2, RoundingMode.HALF_UP);

                if (amount.compareTo(BigDecimal.ZERO) < 0) {
                    amount = BigDecimal.ZERO;
                }
            }

            PaymentEntity paymentEntity = new PaymentEntity(
                paymentId,
                amount,
                PaymentStatus.UNPAID
            );

            paymentEntities.add(paymentEntity);
        }

        return paymentEntities;
    }

    private BigDecimal calculateAnnuityPayment(BigDecimal loanAmount, BigDecimal monthlyRate, int termMonths) {
        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            return loanAmount.divide(BigDecimal.valueOf(termMonths), 2, RoundingMode.HALF_UP);
        }

        BigDecimal numerator = monthlyRate.multiply(loanAmount);
        BigDecimal denominator = BigDecimal.ONE.subtract(
            BigDecimal.ONE.divide(BigDecimal.ONE.add(monthlyRate).pow(termMonths, MathContext.DECIMAL128), MathContext.DECIMAL128)
        );

        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }
}
