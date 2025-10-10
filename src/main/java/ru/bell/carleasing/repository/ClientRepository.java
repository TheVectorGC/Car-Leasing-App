package ru.bell.carleasing.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import ru.bell.carleasing.model.entity.ClientEntity;

public interface ClientRepository {
    Optional<ClientEntity> findByClientId(UUID clientId);
    List<ClientEntity> findByFullName(String fullName);
    Optional<ClientEntity> findByPassportNumber(String passportNumber);
    Optional<ClientEntity> findByFullNameAndPassportNumber(String fullName, String passportNumber);
    boolean existsByPassportNumber(String passportNumber);
    boolean existsByPhoneNumber(String phoneNumber);
    List<ClientEntity> findAll();
    <S extends ClientEntity> S save(S entity);
}
