package ru.bell.carleasing.service;

import java.util.List;
import java.util.UUID;
import ru.bell.carleasing.model.dto.response.LeasingContractResponseDto;
import ru.bell.carleasing.model.entity.LeasingContractEntity;

public interface LeasingContractService {
    void saveLeasingContract(LeasingContractEntity leasingContractEntity);
    List<LeasingContractResponseDto> getActiveLeasingContracts();
    LeasingContractResponseDto getLeasingContractByLeasingContractId(UUID leasingContractId);
    List<LeasingContractResponseDto> getLeasingContractsByClientId(UUID clientId);
}
