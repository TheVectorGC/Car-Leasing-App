package ru.bell.carleasing.service.impl;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.carleasing.exception.LeasingContractNotFoundException;
import ru.bell.carleasing.model.dto.response.LeasingContractResponseDto;
import ru.bell.carleasing.model.entity.LeasingContractEntity;
import ru.bell.carleasing.model.enumeration.LeasingContractStatus;
import ru.bell.carleasing.repository.LeasingContractRepository;
import ru.bell.carleasing.service.LeasingContractService;
import ru.bell.carleasing.service.PaymentService;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeasingContractServiceImpl implements LeasingContractService {
    private final LeasingContractRepository leasingContractRepository;
    private final PaymentService paymentService;
    private final MappingService mappingService;

    @Override
    @Transactional
    public void saveLeasingContract(LeasingContractEntity leasingContractEntity) {
        leasingContractRepository.save(leasingContractEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeasingContractResponseDto> getActiveLeasingContracts() {
        List<LeasingContractEntity> leasingContractEntities = leasingContractRepository.findByStatus(LeasingContractStatus.ACTIVE);
        return mapToLeasingContractResponseDto(leasingContractEntities);
    }

    @Override
    @Transactional(readOnly = true)
    public LeasingContractResponseDto getLeasingContractByLeasingContractId(UUID leasingContractId) {
        LeasingContractEntity leasingContractEntity = leasingContractRepository.findByLeasingContractId(leasingContractId)
            .orElseThrow(() -> new LeasingContractNotFoundException("Leasing contract with ID '" + leasingContractId + "' not found."));
        return mappingService.mapToLeasingContractResponseDto(
            leasingContractEntity,
            paymentService.getPaymentsByLeasingContractId(leasingContractEntity.getLeasingContractId())
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeasingContractResponseDto> getLeasingContractsByClientId(UUID clientId) {
        List<LeasingContractEntity> leasingContractEntities = leasingContractRepository.findByClientClientId(clientId);
        if (leasingContractEntities.isEmpty()) {
            throw new LeasingContractNotFoundException("Leasing contract with client ID '" + clientId + "' not found.");
        }
        return mapToLeasingContractResponseDto(leasingContractEntities);
    }

    private List<LeasingContractResponseDto> mapToLeasingContractResponseDto(List<LeasingContractEntity> leasingContractEntities) {
        return leasingContractEntities.stream()
            .map(leasingContractEntity -> mappingService.mapToLeasingContractResponseDto(
                leasingContractEntity,
                paymentService.getPaymentsByLeasingContractId(leasingContractEntity.getLeasingContractId())
            ))
            .toList();
    }
}
