package ru.bell.carleasing.service.impl;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.carleasing.exception.CarNotFoundException;
import ru.bell.carleasing.exception.ClientNotFoundException;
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
        ClientEntity clientEntity = clientService.getClientByClientId(leasingContractRequestDto.clientId())
            .orElseThrow(() -> new ClientNotFoundException("Client with ID '" + leasingContractRequestDto.clientId() + "' not found."));

        CarEntity carEntity = carService.getCarByVin(leasingContractRequestDto.carVin())
            .orElseThrow(() -> new CarNotFoundException("Car with VIN '" + leasingContractRequestDto.carVin() + "' not found."));

        UUID leasingContractId = UUID.randomUUID();
        LeasingContractEntity leasingContractEntity = new LeasingContractEntity(
            leasingContractId,
            clientEntity,
            carEntity,
            leasingContractRequestDto.termMonths(),
            leasingContractRequestDto.initialPayment(),
            leasingContractRequestDto.interestRate(),
            LeasingContractStatus.ACTIVE
        );

        carEntity.setStatus(CarStatus.IN_LEASING);

        leasingContractService.saveLeasingContract(leasingContractEntity);

        paymentService.generateAndSavePayments(leasingContractId, leasingContractRequestDto.termMonths(),
            leasingContractRequestDto.initialPayment(), leasingContractRequestDto.interestRate(), carEntity.getPrice());

        carService.saveCar(carEntity);
    }

    @Override
    @Transactional
    public void processPayment(ProcessPaymentRequestDto processPaymentRequestDto) {
        UUID leasingContractId = processPaymentRequestDto.leasingContractId();

        LeasingContractResponseDto leasingContractResponseDto = leasingContractService
            .getLeasingContractByLeasingContractId(processPaymentRequestDto.leasingContractId());
        if (leasingContractResponseDto.status() == LeasingContractStatus.CLOSED) {
            throw new LeasingContractAlreadyClosedException(
                "Cannot process payment: leasing contract '" + leasingContractId + "' is already closed."
            );
        }

        List<PaymentResponseDto> payments = paymentService.getPaymentsByLeasingContractId(leasingContractId);
        if (payments.isEmpty()) {
            throw new LeasingContractNotFoundException(
                "No payments found for leasing contract '" + leasingContractId + "'."
            );
        }

        BigDecimal actualAmount = processPaymentRequestDto.amount();
        BigDecimal expectedAmount = payments.get(0).amount();
        if (actualAmount.compareTo(expectedAmount) != 0) {
            throw new PaymentAmountMismatchException("Invalid payment amount: expected '" + expectedAmount.toPlainString() +
                "', but received '" + actualAmount.toPlainString() + "'.");
        }

        PaymentResponseDto unpaidPayment = payments.stream()
            .filter(payment -> payment.status() == PaymentStatus.UNPAID)
            .min(Comparator.comparingInt(payment -> payment.paymentId().getPaymentNumber()))
            .orElseThrow(() -> new LeasingContractAlreadyClosedException(
                "Cannot process payment: all payments for contract '" + leasingContractId + "' are already paid."
            ));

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
    }

    private void closeLeasingContract(LeasingContractResponseDto leasingContractResponseDto) {
        UUID clientId = leasingContractResponseDto.clientResponseDto().clientId();
        ClientEntity clientEntity = clientService.getClientByClientId(clientId)
            .orElseThrow(() -> new ClientNotFoundException("Client with ID '" + clientId + "' not found."));

        String carVin = leasingContractResponseDto.carDto().vin();
        CarEntity carEntity = carService.getCarByVin(carVin)
            .orElseThrow(() -> new CarNotFoundException("Car with VIN '" + carVin + "' not found."));
        carEntity.setStatus(CarStatus.AVAILABLE);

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
    }
}
