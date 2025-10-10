package ru.bell.carleasing.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import ru.bell.carleasing.model.dto.CarDto;
import ru.bell.carleasing.model.dto.ClientDto;
import ru.bell.carleasing.model.enumeration.LeasingContractStatus;

@Schema(description = "Response DTO representing a leasing contract with full details.")
public record LeasingContractResponseDto(
    @Schema(description = "Unique identifier of the leasing contract.", example = "229afb90-d1d5-492b-9114-d21f9901daa9")
    UUID leasingContractId,
    @Schema(description = "Client details associated with the contract.")
    ClientDto clientDto,
    @Schema(description = "Car details associated with the contract.")
    CarDto carDto,
    @Schema(description = "Term of the contract in months.", example = "12")
    int termMonths,
    @Schema(description = "Initial payment amount.", example = "5000.00")
    BigDecimal initialPayment,
    @Schema(description = "Interest rate of the contract.", example = "4.4")
    double interestRate,
    @Schema(description = "Current status of the leasing contract.", example = "ACTIVE")
    LeasingContractStatus status,
    @Schema(description = "List of payments associated with the contract.")
    List<PaymentResponseDto> paymentsList
) {}
