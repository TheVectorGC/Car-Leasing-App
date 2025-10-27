package ru.bell.carleasing.model.dto.kafka;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.bell.carleasing.model.dto.request.ClientRequestDto;

@Schema(description = "Kafka message for client creation")
public record ClientCreationMessage(
    @Schema(description = "Client creation data")
    ClientRequestDto clientData
) {}