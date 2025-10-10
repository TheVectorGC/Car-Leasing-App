package ru.bell.carleasing.controller.exceptionHandler;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record ValidationErrorResponse(
    @Schema(description = "Short error type.")
    String error,
    @Schema(description = "Map of field names to error messages.")
    Map<String, List<String>> validationErrors,
    @Schema(description = "Timestamp of the error.")
    LocalDateTime timestamp,
    @Schema(description = "HTTP status code.")
    int status
) {}
