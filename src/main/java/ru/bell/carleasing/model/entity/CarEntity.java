package ru.bell.carleasing.model.entity;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.bell.carleasing.model.enumeration.CarStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarEntity {
    String vin;
    String brand;
    String model;
    int releaseYear;
    BigDecimal price;
    CarStatus status;
}
