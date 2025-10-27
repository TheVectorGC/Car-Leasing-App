package ru.bell.carleasing.model.dto.rabbitmq;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(description = "Base RabbitMQ message DTO")
public record RabbitMQMessage(
    @Schema(description = "Unique message ID")
    UUID messageId,

    @Schema(description = "Message type")
    String messageType,

    @Schema(description = "Timestamp when message was created")
    Long timestamp
) {}