package ru.bell.carleasing.model.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record PaymentsSearchRequestDto(
    @NotNull(message = "Leasing contract ID can't be null.")
    UUID leasingContractId
) {}
