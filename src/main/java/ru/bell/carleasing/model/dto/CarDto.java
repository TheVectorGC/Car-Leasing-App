package ru.bell.carleasing.model.dto;

import java.math.BigDecimal;
import ru.bell.carleasing.model.enumeration.CarStatus;

public record CarDto(
    String vin,
    String brand,
    String model,
    int releaseYear,
    BigDecimal price,
    CarStatus status
) {}
