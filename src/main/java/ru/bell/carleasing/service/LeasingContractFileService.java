package ru.bell.carleasing.service;

import ru.bell.carleasing.model.entity.LeasingContractEntity;

public interface LeasingContractFileService {
    void saveToFile(LeasingContractEntity leasingContractEntity);
}
