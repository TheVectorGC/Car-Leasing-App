package ru.bell.carleasing.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import ru.bell.carleasing.model.entity.LeasingContractEntity;
import ru.bell.carleasing.model.enumeration.LeasingContractStatus;

public interface LeasingContractRepository {
    Optional<LeasingContractEntity> findByLeasingContractId(UUID leasingContractId);
    List<LeasingContractEntity> findByClientClientId(UUID clientId);
    List<LeasingContractEntity> findByStatus(LeasingContractStatus leasingContractStatus);
    <S extends LeasingContractEntity> S save(S entity);
}
