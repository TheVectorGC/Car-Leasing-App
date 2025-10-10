package ru.bell.carleasing.model.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record ClientsContractsRequestDto(
    @NotNull(message = "Client ID can't be null.")
    UUID clientID
) {}
