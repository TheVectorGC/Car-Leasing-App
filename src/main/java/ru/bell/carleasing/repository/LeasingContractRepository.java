package ru.bell.carleasing.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.bell.carleasing.model.entity.LeasingContractEntity;
import ru.bell.carleasing.model.enumeration.LeasingContractStatus;

@Repository
public interface LeasingContractRepository extends JpaRepository<LeasingContractEntity, UUID> {
    @EntityGraph(attributePaths = {"client", "car"})
    Optional<LeasingContractEntity> findByLeasingContractId(UUID leasingContractId);

    @EntityGraph(attributePaths = {"client", "car"})
    List<LeasingContractEntity> findByClientClientId(UUID clientId);

    @EntityGraph(attributePaths = {"client", "car"})
    List<LeasingContractEntity> findByStatus(LeasingContractStatus leasingContractStatus);

    boolean existsByLeasingContractId(UUID leasingContractId);
}
