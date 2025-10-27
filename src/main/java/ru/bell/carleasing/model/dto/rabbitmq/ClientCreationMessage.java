package ru.bell.carleasing.model.dto.rabbitmq;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.bell.carleasing.model.dto.request.ClientRequestDto;

@Schema(description = "RabbitMQ message for client creation")
public record ClientCreationMessage(
    RabbitMQMessage messageHeader,

    @Schema(description = "Client creation data")
    ClientRequestDto clientData
) {}