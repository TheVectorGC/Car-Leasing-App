package ru.bell.carleasing.repository;

import java.util.List;
import java.util.UUID;
import ru.bell.carleasing.model.entity.PaymentEntity;

public interface PaymentRepository {
    List<PaymentEntity> findByPaymentIdLeasingContractId(UUID leasingContractId);
    <S extends PaymentEntity> S save(S entity);
    <S extends PaymentEntity> List<S> saveAll(Iterable<S> entities);
}
