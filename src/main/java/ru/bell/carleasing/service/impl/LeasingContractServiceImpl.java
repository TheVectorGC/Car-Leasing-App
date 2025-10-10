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
import ru.bell.carleasing.service.LeasingContractFileService;
import ru.bell.carleasing.service.LeasingContractService;
import ru.bell.carleasing.service.MappingService;
import ru.bell.carleasing.service.PaymentService;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeasingContractServiceImpl implements LeasingContractService {
    private final LeasingContractRepository leasingContractRepository;
    private final PaymentService paymentService;
    private final MappingService mappingService;
    private final LeasingContractFileService leasingContractFileService;

    @Override
    @Transactional
    public void saveLeasingContract(LeasingContractEntity leasingContractEntity) {
        leasingContractRepository.save(leasingContractEntity);
        leasingContractFileService.saveToFile(leasingContractEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeasingContractResponseDto> getActiveLeasingContracts() {
        log.info("Fetching all active leasing contracts.");
        List<LeasingContractEntity> leasingContractEntities = leasingContractRepository.findByStatus(LeasingContractStatus.ACTIVE);

        List<LeasingContractResponseDto> result = mapToLeasingContractResponseDto(leasingContractEntities);
        log.info("Active leasing contracts retrieved: {}.", result.size());

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public LeasingContractResponseDto getLeasingContractByLeasingContractId(UUID leasingContractId) {
        log.info("Fetching leasing contract by ID: {}.", leasingContractId);
        LeasingContractEntity leasingContractEntity = leasingContractRepository.findByLeasingContractId(leasingContractId)
            .orElseThrow(() -> new LeasingContractNotFoundException("Leasing contract with ID '" + leasingContractId + "' not found."));

        LeasingContractResponseDto result = mappingService.mapToLeasingContractResponseDto(
            leasingContractEntity,
            paymentService.getPaymentsByLeasingContractId(leasingContractEntity.getLeasingContractId())
        );
        log.info("Successfully retrieved leasing contract with ID: {}.", leasingContractId);

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeasingContractResponseDto> getLeasingContractsByClientId(UUID clientId) {
        log.info("Fetching leasing contracts for client ID: {}.", clientId);
        List<LeasingContractEntity> leasingContractEntities = leasingContractRepository.findByClientClientId(clientId);

        if (leasingContractEntities.isEmpty()) {
            log.warn("No leasing contracts found for client ID: {}.", clientId);
            throw new LeasingContractNotFoundException("Leasing contract with client ID '" + clientId + "' not found.");
        }

        List<LeasingContractResponseDto> result = mapToLeasingContractResponseDto(leasingContractEntities);
        log.info("Leasing contracts for client ID: {} retrieved: {} .",  clientId, result.size());

        return result;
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
