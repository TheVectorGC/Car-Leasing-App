package ru.bell.carleasing.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.bell.carleasing.model.enumeration.CarStatus;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "cars")
public class CarEntity {
    @Id
    String vin;

    @Column(nullable = false)
    String brand;

    @Column(nullable = false)
    String model;

    @Column(name = "release_year", nullable = false)
    int releaseYear;

    @Column(nullable = false, precision = 18, scale = 2)
    BigDecimal price;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    CarStatus status;
}
