package ru.bell.carleasing.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.bell.carleasing.model.entity.ClientEntity;

@Repository
public interface ClientRepository extends JpaRepository<ClientEntity, UUID> {
    Optional<ClientEntity> findByClientId(UUID clientId);
    List<ClientEntity> findByFullName(String fullName);
    Optional<ClientEntity> findByPassportNumber(String passportNumber);
    Optional<ClientEntity> findByFullNameAndPassportNumber(String fullName, String passportNumber);
    boolean existsByPassportNumber(String passportNumber);
    boolean existsByPhoneNumber(String phoneNumber);
}
