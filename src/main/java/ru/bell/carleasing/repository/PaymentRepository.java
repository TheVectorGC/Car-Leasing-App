package ru.bell.carleasing.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.bell.carleasing.model.entity.PaymentEntity;
import ru.bell.carleasing.model.entity.PaymentId;

@Repository
public interface PaymentRepository extends JpaRepository<PaymentEntity, PaymentId> {
    List<PaymentEntity> findByPaymentIdLeasingContractId(UUID leasingContractId);

}
