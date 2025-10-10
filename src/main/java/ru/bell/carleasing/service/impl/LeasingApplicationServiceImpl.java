package ru.bell.carleasing.service.impl;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.carleasing.exception.CarAlreadyInLeasingException;
import ru.bell.carleasing.exception.CarNotFoundException;
import ru.bell.carleasing.exception.ClientNotFoundException;
import ru.bell.carleasing.exception.InitialPaymentExceedsCarPriceException;
import ru.bell.carleasing.exception.LeasingContractAlreadyClosedException;
import ru.bell.carleasing.exception.LeasingContractNotFoundException;
import ru.bell.carleasing.exception.PaymentAmountMismatchException;
import ru.bell.carleasing.model.dto.request.LeasingContractRequestDto;
import ru.bell.carleasing.model.dto.request.ProcessPaymentRequestDto;
import ru.bell.carleasing.model.dto.response.LeasingContractResponseDto;
import ru.bell.carleasing.model.dto.response.PaymentResponseDto;
import ru.bell.carleasing.model.entity.CarEntity;
import ru.bell.carleasing.model.entity.ClientEntity;
import ru.bell.carleasing.model.entity.LeasingContractEntity;
import ru.bell.carleasing.model.entity.PaymentEntity;
import ru.bell.carleasing.model.enumeration.CarStatus;
import ru.bell.carleasing.model.enumeration.LeasingContractStatus;
import ru.bell.carleasing.model.enumeration.PaymentStatus;
import ru.bell.carleasing.service.CarService;
import ru.bell.carleasing.service.ClientService;
import ru.bell.carleasing.service.LeasingApplicationService;
import ru.bell.carleasing.service.LeasingContractService;
import ru.bell.carleasing.service.PaymentService;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeasingApplicationServiceImpl implements LeasingApplicationService {
    private final ClientService clientService;
    private final CarService carService;
    private final LeasingContractService leasingContractService;
    private final PaymentService paymentService;

    @Override
    @Transactional
    public void createLeasingContract(LeasingContractRequestDto leasingContractRequestDto) {
        log.info("Starting leasing contract creation for client ID: {} and car VIN: {}.",
            leasingContractRequestDto.clientId(), leasingContractRequestDto.carVin());

        ClientEntity clientEntity = clientService.getClientByClientId(leasingContractRequestDto.clientId())
            .orElseThrow(() -> {
                log.warn("Client not found with ID: {}.", leasingContractRequestDto.clientId());
                return new ClientNotFoundException("Client with ID '" + leasingContractRequestDto.clientId() + "' not found.");
            });

        CarEntity carEntity = carService.getCarByVin(leasingContractRequestDto.carVin())
            .orElseThrow(() -> {
                log.warn("Car not found with VIN: {}.", leasingContractRequestDto.carVin());
                return new CarNotFoundException("Car with VIN '" + leasingContractRequestDto.carVin() + "' not found.");
            });

        if (carEntity.getStatus() == CarStatus.IN_LEASING) {
            log.warn("Car with VIN '" + leasingContractRequestDto.carVin() + "' already in leasing.");
            throw new CarAlreadyInLeasingException("Car with VIN '" + leasingContractRequestDto.carVin() + "' already in leasing.");
        }

        if (leasingContractRequestDto.initialPayment().compareTo(carEntity.getPrice()) > 0) {
            log.warn("Initial payment '{}' exceeds car price '{}'. Leasing contract cannot be created.",
                leasingContractRequestDto.initialPayment(), carEntity.getPrice());
            throw new InitialPaymentExceedsCarPriceException("Initial payment cannot exceed the total car price.");
        }

        LeasingContractEntity leasingContractEntity = LeasingContractEntity.builder()
            .client(clientEntity)
            .car(carEntity)
            .termMonths(leasingContractRequestDto.termMonths())
            .initialPayment(leasingContractRequestDto.initialPayment())
            .interestRate(leasingContractRequestDto.interestRate())
            .status(LeasingContractStatus.ACTIVE)
            .build();

        carEntity.setStatus(CarStatus.IN_LEASING);
        log.info("Updated car status to IN_LEASING for VIN: {}.", carEntity.getVin());

        leasingContractService.saveLeasingContract(leasingContractEntity);

        UUID leasingContractId = leasingContractEntity.getLeasingContractId();
        log.info("Leasing contract saved successfully with ID: {}.", leasingContractId);

        paymentService.generateAndSavePayments(
            leasingContractId,
            leasingContractRequestDto.termMonths(),
            leasingContractRequestDto.initialPayment(),
            leasingContractRequestDto.interestRate(),
            carEntity.getPrice()
        );
        log.info("Payment schedule generated for leasing contract ID: {}.", leasingContractId);

        carService.saveCar(carEntity);
        log.info("Leasing contract creation completed successfully for contract ID: {}.", leasingContractId);
    }

    @Override
    @Transactional
    public void processPayment(ProcessPaymentRequestDto processPaymentRequestDto) {
        UUID leasingContractId = processPaymentRequestDto.leasingContractId();
        log.info("Starting payment processing for leasing contract ID: {}.", leasingContractId);

        LeasingContractResponseDto leasingContractResponseDto = leasingContractService
            .getLeasingContractByLeasingContractId(processPaymentRequestDto.leasingContractId());

        if (leasingContractResponseDto.status() == LeasingContractStatus.CLOSED) {
            log.warn("Attempt to process payment for already closed leasing contract ID: {}.", leasingContractId);
            throw new LeasingContractAlreadyClosedException(
                "Cannot process payment: leasing contract '" + leasingContractId + "' is already closed."
            );
        }

        List<PaymentResponseDto> payments = paymentService.getPaymentsByLeasingContractId(leasingContractId);

        if (payments.isEmpty()) {
            log.warn("No payments found for leasing contract ID: {}.", leasingContractId);
            throw new LeasingContractNotFoundException(
                "No payments found for leasing contract '" + leasingContractId + "'."
            );
        }

        PaymentResponseDto unpaidPayment = payments.stream()
            .filter(payment -> payment.status() == PaymentStatus.UNPAID)
            .min(Comparator.comparingInt(payment -> payment.paymentId().getPaymentNumber()))
            .orElseThrow(() -> {
                log.warn("All payments are already paid for leasing contract ID: {}.", leasingContractId);
                return new LeasingContractAlreadyClosedException(
                    "Cannot process payment: all payments for contract '" + leasingContractId + "' are already paid.");
            });

        log.info("Found unpaid payment for contract ID: {}, payment number: {}, amount: {}.",
            leasingContractId, unpaidPayment.paymentId().getPaymentNumber(), unpaidPayment.amount());

        BigDecimal actualAmount = processPaymentRequestDto.amount();
        BigDecimal expectedAmount = unpaidPayment.amount();

        if (actualAmount.compareTo(expectedAmount) != 0) {
            log.warn("Payment amount mismatch for contract ID: {}. Expected: {}, Received: {}.",
                leasingContractId, expectedAmount.toPlainString(), actualAmount.toPlainString());
            throw new PaymentAmountMismatchException("Invalid payment amount: expected '" + expectedAmount.toPlainString() +
                "', but received '" + actualAmount.toPlainString() + "'.");
        }

        paymentService.savePayment(new PaymentEntity(
            unpaidPayment.paymentId(),
            unpaidPayment.amount(),
            PaymentStatus.PAID
        ));

        boolean hasUnpaid = payments.stream()
            .anyMatch(payment -> payment.status() == PaymentStatus.UNPAID && !payment.paymentId().equals(unpaidPayment.paymentId()));

        if (!hasUnpaid) {
            closeLeasingContract(leasingContractResponseDto);
        }

        log.info("Payment processing completed successfully for leasing contract ID: {}.", leasingContractId);
    }

    private void closeLeasingContract(LeasingContractResponseDto leasingContractResponseDto) {
        UUID clientId = leasingContractResponseDto.clientDto().clientId();
        String carVin = leasingContractResponseDto.carDto().vin();

        log.info("Closing leasing contract ID: {} for client ID: {} and car VIN: {}.",
            leasingContractResponseDto.leasingContractId(), clientId, carVin);

        ClientEntity clientEntity = clientService.getClientByClientId(clientId)
            .orElseThrow(() -> {
                log.warn("Client not found during contract closure with ID: {}.", clientId);
                return new ClientNotFoundException("Client with ID '" + clientId + "' not found.");
            });

        CarEntity carEntity = carService.getCarByVin(carVin)
            .orElseThrow(() -> {
                log.warn("Car not found during contract closure with VIN: {}.", carVin);
                return new CarNotFoundException("Car with VIN '" + carVin + "' not found.");
            });

        carEntity.setStatus(CarStatus.AVAILABLE);
        log.info("Car status updated to AVAILABLE for VIN: {}.", carVin);

        leasingContractService.saveLeasingContract(new LeasingContractEntity(
            leasingContractResponseDto.leasingContractId(),
            clientEntity,
            carEntity,
            leasingContractResponseDto.termMonths(),
            leasingContractResponseDto.initialPayment(),
            leasingContractResponseDto.interestRate(),
            LeasingContractStatus.CLOSED
        ));

        carService.saveCar(carEntity);

        log.info("Leasing contract closed successfully for contract ID: {}.",
            leasingContractResponseDto.leasingContractId());
    }
}
