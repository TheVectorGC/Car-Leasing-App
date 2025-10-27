package ru.bell.carleasing.model.dto.rabbitmq;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.bell.carleasing.model.dto.request.CarRequestDto;

@Schema(description = "RabbitMQ message for car creation")
public record CarCreationMessage(
    RabbitMQMessage messageHeader,

    @Schema(description = "Car creation data")
    CarRequestDto carData
) {}