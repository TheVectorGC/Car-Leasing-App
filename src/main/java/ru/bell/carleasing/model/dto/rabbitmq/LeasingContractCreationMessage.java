package ru.bell.carleasing.model.dto.rabbitmq;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.bell.carleasing.model.dto.request.LeasingContractRequestDto;

@Schema(description = "RabbitMQ message for leasing contract creation")
public record LeasingContractCreationMessage(
    RabbitMQMessage messageHeader,

    @Schema(description = "Leasing contract creation data")
    LeasingContractRequestDto leasingContractData
) {}