package ru.bell.carleasing.model.entity;

import java.math.BigDecimal;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.bell.carleasing.model.enumeration.LeasingContractStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeasingContractEntity {
    UUID leasingContractId;
    ClientEntity client;
    CarEntity car;
    int termMonths;
    BigDecimal initialPayment;
    double interestRate;
    LeasingContractStatus status;
}
