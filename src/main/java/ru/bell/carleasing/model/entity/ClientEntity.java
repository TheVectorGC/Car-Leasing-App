package ru.bell.carleasing.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "clients")
public class ClientEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID clientId;

    @Column(name = "full_name", nullable = false)
    String fullName;

    @Column(name = "passport_number", unique = true, nullable = false)
    String passportNumber;

    @Column(name = "phone_number", unique = true, nullable = false)
    String phoneNumber;
}
