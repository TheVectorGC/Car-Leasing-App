package ru.bell.carleasing.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.bell.carleasing.model.enumeration.LeasingContractStatus;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "leasing_contracts")
public class LeasingContractEntity {
    @Id
    @Column(name = "leasing_contract_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID leasingContractId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    ClientEntity client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_vin", referencedColumnName = "vin", nullable = false)
    CarEntity car;

    @Column(name = "term_months", nullable = false)
    int termMonths;

    @Column(name = "initial_payment", nullable = false, precision = 18, scale = 2)
    BigDecimal initialPayment;

    @Column(name = "interest_rate", nullable = false)
    double interestRate;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    LeasingContractStatus status;
}
