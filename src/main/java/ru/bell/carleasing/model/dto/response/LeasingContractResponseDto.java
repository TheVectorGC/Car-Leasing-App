package ru.bell.carleasing.model.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import ru.bell.carleasing.model.dto.CarDto;
import ru.bell.carleasing.model.dto.ClientDto;
import ru.bell.carleasing.model.enumeration.LeasingContractStatus;

public record LeasingContractResponseDto(
    UUID leasingContractId,
    ClientDto clientDto,
    CarDto carDto,
    int termMonths,
    BigDecimal initialPayment,
    double interestRate,
    LeasingContractStatus status,
    List<PaymentResponseDto> paymentsList
) {}
