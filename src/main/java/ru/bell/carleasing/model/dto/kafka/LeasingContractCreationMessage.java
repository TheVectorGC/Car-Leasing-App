package ru.bell.carleasing.model.dto.kafka;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.bell.carleasing.model.dto.request.LeasingContractRequestDto;

@Schema(description = "Kafka message for leasing contract creation")
public record LeasingContractCreationMessage(
    @Schema(description = "Leasing contract creation data")
    LeasingContractRequestDto leasingContractData
) {}