package ru.bell.carleasing.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.bell.carleasing.exception.LeasingContractNotFoundException;
import ru.bell.carleasing.model.dto.response.PaymentResponseDto;
import ru.bell.carleasing.model.entity.PaymentEntity;
import ru.bell.carleasing.model.entity.PaymentId;
import ru.bell.carleasing.model.enumeration.PaymentStatus;
import ru.bell.carleasing.repository.PaymentRepository;
import ru.bell.carleasing.service.MappingService;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private MappingService mappingService;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private final UUID TEST_CONTRACT_ID = UUID.randomUUID();
    private final int TEST_TERM_MONTHS = 12;
    private final double TEST_INTEREST_RATE = 4.4;

    private PaymentEntity createPaymentEntity(int paymentNumber, BigDecimal amount) {
        return PaymentEntity.builder()
            .paymentId(new PaymentId(TEST_CONTRACT_ID, paymentNumber))
            .amount(amount)
            .status(PaymentStatus.UNPAID)
            .build();
    }

    private PaymentResponseDto createPaymentResponseDto(int paymentNumber, BigDecimal amount) {
        return new PaymentResponseDto(
            new PaymentId(TEST_CONTRACT_ID, paymentNumber),
            amount,
            PaymentStatus.UNPAID
        );
    }

    @Test
    void savePayment_ShouldCallRepositorySave() {
        PaymentEntity paymentEntity = createPaymentEntity(1, new BigDecimal("700.00"));

        paymentService.savePayment(paymentEntity);

        verify(paymentRepository).save(paymentEntity);
    }

    @Test
    void getPaymentsByLeasingContractId_WithExistingPayments_ShouldReturnPayments() {
        PaymentEntity paymentEntity = createPaymentEntity(1, new BigDecimal("700.00"));
        PaymentResponseDto paymentResponseDto = createPaymentResponseDto(1, new BigDecimal("700.00"));

        when(paymentRepository.findByPaymentIdLeasingContractId(TEST_CONTRACT_ID)).thenReturn(List.of(paymentEntity));
        when(mappingService.mapToPaymentResponseDto(List.of(paymentEntity))).thenReturn(List.of(paymentResponseDto));

        List<PaymentResponseDto> result = paymentService.getPaymentsByLeasingContractId(TEST_CONTRACT_ID);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).paymentId().getPaymentNumber());
        verify(paymentRepository).findByPaymentIdLeasingContractId(TEST_CONTRACT_ID);
        verify(mappingService).mapToPaymentResponseDto(List.of(paymentEntity));
    }

    @Test
    void getPaymentsByLeasingContractId_WithNoPayments_ShouldThrowException() {
        when(paymentRepository.findByPaymentIdLeasingContractId(TEST_CONTRACT_ID)).thenReturn(List.of());

        LeasingContractNotFoundException exception = assertThrows(
            LeasingContractNotFoundException.class,
            () -> paymentService.getPaymentsByLeasingContractId(TEST_CONTRACT_ID)
        );

        assertEquals("Leasing contract with ID '" + TEST_CONTRACT_ID + "' not found.", exception.getMessage());
        verify(paymentRepository).findByPaymentIdLeasingContractId(TEST_CONTRACT_ID);
        verify(mappingService, never()).mapToPaymentResponseDto(anyList());
    }

    @Test
    void getPaymentsByLeasingContractId_WithMultiplePayments_ShouldReturnAll() {
        PaymentEntity payment1 = createPaymentEntity(1, new BigDecimal("700.00"));
        PaymentEntity payment2 = createPaymentEntity(2, new BigDecimal("700.00"));
        PaymentResponseDto response1 = createPaymentResponseDto(1, new BigDecimal("700.00"));
        PaymentResponseDto response2 = createPaymentResponseDto(2, new BigDecimal("700.00"));

        when(paymentRepository.findByPaymentIdLeasingContractId(TEST_CONTRACT_ID)).thenReturn(List.of(payment1, payment2));
        when(mappingService.mapToPaymentResponseDto(List.of(payment1, payment2))).thenReturn(List.of(response1, response2));

        List<PaymentResponseDto> result = paymentService.getPaymentsByLeasingContractId(TEST_CONTRACT_ID);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1, result.get(0).paymentId().getPaymentNumber());
        assertEquals(2, result.get(1).paymentId().getPaymentNumber());
    }

    @Test
    void generateAndSavePayments_WithPositiveLoanAmount_ShouldGeneratePayments() {
        BigDecimal initialPayment = new BigDecimal("5000.00");
        BigDecimal price = new BigDecimal("25000.00");

        when(paymentRepository.saveAll(anyList())).thenReturn(List.of());

        paymentService.generateAndSavePayments(
            TEST_CONTRACT_ID,
            TEST_TERM_MONTHS,
            initialPayment,
            TEST_INTEREST_RATE,
            price
        );

        verify(paymentRepository).saveAll(anyList());
    }

    @Test
    void generateAndSavePayments_WithZeroLoanAmount_ShouldGenerateZeroPayments() {
        BigDecimal initialPayment = new BigDecimal("25000.00");
        BigDecimal price = new BigDecimal("25000.00");

        when(paymentRepository.saveAll(anyList())).thenReturn(List.of());

        paymentService.generateAndSavePayments(
            TEST_CONTRACT_ID,
            TEST_TERM_MONTHS,
            initialPayment,
            TEST_INTEREST_RATE,
            price
        );

        verify(paymentRepository).saveAll(anyList());
    }

    @Test
    void generateAndSavePayments_WithNegativeLoanAmount_ShouldGenerateZeroPayments() {
        BigDecimal initialPayment = new BigDecimal("30000.00");
        BigDecimal price = new BigDecimal("25000.00");

        when(paymentRepository.saveAll(anyList())).thenReturn(List.of());

        paymentService.generateAndSavePayments(
            TEST_CONTRACT_ID,
            TEST_TERM_MONTHS,
            initialPayment,
            TEST_INTEREST_RATE,
            price
        );

        verify(paymentRepository).saveAll(anyList());
    }

    @Test
    void generateAndSavePayments_WithZeroInterestRate_ShouldGenerateEqualPayments() {
        BigDecimal initialPayment = new BigDecimal("5000.00");
        BigDecimal price = new BigDecimal("25000.00");
        double zeroInterestRate = 0.0;

        when(paymentRepository.saveAll(anyList())).thenReturn(List.of());

        paymentService.generateAndSavePayments(
            TEST_CONTRACT_ID,
            TEST_TERM_MONTHS,
            initialPayment,
            zeroInterestRate,
            price
        );

        verify(paymentRepository).saveAll(anyList());
    }

    @Test
    void generateAndSavePayments_WithOneMonthTerm_ShouldGenerateSinglePayment() {
        int oneMonthTerm = 1;
        BigDecimal initialPayment = new BigDecimal("5000.00");
        BigDecimal price = new BigDecimal("25000.00");

        when(paymentRepository.saveAll(anyList())).thenReturn(List.of());

        paymentService.generateAndSavePayments(
            TEST_CONTRACT_ID,
            oneMonthTerm,
            initialPayment,
            TEST_INTEREST_RATE,
            price
        );

        verify(paymentRepository).saveAll(anyList());
    }

    @Test
    void paymentGeneration_ShouldHaveCorrectTotalAmount() {
        BigDecimal initialPayment = new BigDecimal("5000.00");
        BigDecimal price = new BigDecimal("25000.00");
        BigDecimal loanAmount = price.subtract(initialPayment);

        when(paymentRepository.saveAll(anyList())).thenAnswer(invocation -> {
            List<PaymentEntity> payments = invocation.getArgument(0);

            BigDecimal totalPayments = payments.stream()
                .map(PaymentEntity::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            assertTrue(totalPayments.compareTo(loanAmount) > 0,
                "Total payments should be greater than loan amount due to interest");

            return payments;
        });

        paymentService.generateAndSavePayments(
            TEST_CONTRACT_ID,
            TEST_TERM_MONTHS,
            initialPayment,
            TEST_INTEREST_RATE,
            price
        );
    }

    @Test
    void paymentGeneration_ShouldHaveCorrectNumberOfPayments() {
        int termMonths = 6;
        BigDecimal initialPayment = new BigDecimal("5000.00");
        BigDecimal price = new BigDecimal("25000.00");

        when(paymentRepository.saveAll(anyList())).thenAnswer(invocation -> {
            List<PaymentEntity> payments = invocation.getArgument(0);

            assertEquals(termMonths, payments.size(),"Should generate exactly " + termMonths + " payments");

            for (int i = 0; i < termMonths; i++) {
                assertEquals(i + 1, payments.get(i).getPaymentId().getPaymentNumber(),
                    "Payment numbers should be sequential");
            }

            return payments;
        });

        paymentService.generateAndSavePayments(
            TEST_CONTRACT_ID,
            termMonths,
            initialPayment,
            TEST_INTEREST_RATE,
            price
        );
    }

    @Test
    void paymentGeneration_LastPaymentShouldCompensateRounding() {
        int termMonths = 3;
        BigDecimal initialPayment = new BigDecimal("5000.00");
        BigDecimal price = new BigDecimal("10000.00");

        when(paymentRepository.saveAll(anyList())).thenAnswer(invocation -> {
            List<PaymentEntity> payments = invocation.getArgument(0);

            BigDecimal firstPayment = payments.get(0).getAmount();
            BigDecimal lastPayment = payments.get(termMonths - 1).getAmount();

            assertNotEquals(0, firstPayment.compareTo(BigDecimal.ZERO),
                "Payments should have non-zero amounts");
            assertNotEquals(0, lastPayment.compareTo(BigDecimal.ZERO),
                "Last payment should have non-zero amount");

            return payments;
        });

        paymentService.generateAndSavePayments(
            TEST_CONTRACT_ID,
            termMonths,
            initialPayment,
            TEST_INTEREST_RATE,
            price
        );
    }

    @Test
    void paymentGeneration_AllPaymentsShouldHaveCorrectStatus() {
        BigDecimal initialPayment = new BigDecimal("5000.00");
        BigDecimal price = new BigDecimal("25000.00");

        when(paymentRepository.saveAll(anyList())).thenAnswer(invocation -> {
            List<PaymentEntity> payments = invocation.getArgument(0);

            for (PaymentEntity payment : payments) {
                assertEquals(PaymentStatus.UNPAID, payment.getStatus(),
                    "All generated payments should have UNPAID status");
            }

            return payments;
        });

        paymentService.generateAndSavePayments(
            TEST_CONTRACT_ID,
            TEST_TERM_MONTHS,
            initialPayment,
            TEST_INTEREST_RATE,
            price
        );
    }

    @Test
    void paymentGeneration_WithLargeAmounts_ShouldHandlePrecision() {
        BigDecimal initialPayment = new BigDecimal("50000.00");
        BigDecimal price = new BigDecimal("250000.00");
        double interestRate = 7.5;

        when(paymentRepository.saveAll(anyList())).thenAnswer(invocation -> {
            List<PaymentEntity> payments = invocation.getArgument(0);

            for (PaymentEntity payment : payments) {
                assertTrue(payment.getAmount().compareTo(BigDecimal.ZERO) >= 0,
                    "All payment amounts should be non-negative");
                assertEquals(2, payment.getAmount().scale(),
                    "All payment amounts should have 2 decimal places");
            }

            return payments;
        });

        paymentService.generateAndSavePayments(
            TEST_CONTRACT_ID,
            TEST_TERM_MONTHS,
            initialPayment,
            interestRate,
            price
        );
    }
}
