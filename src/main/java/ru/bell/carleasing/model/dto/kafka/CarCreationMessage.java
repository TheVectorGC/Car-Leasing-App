package ru.bell.carleasing.model.dto.kafka;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.bell.carleasing.model.dto.request.CarRequestDto;

@Schema(description = "Kafka message for car creation")
public record CarCreationMessage(
    @Schema(description = "Car creation data")
    CarRequestDto carData
) {}