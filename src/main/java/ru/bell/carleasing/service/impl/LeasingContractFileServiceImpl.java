package ru.bell.carleasing.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.bell.carleasing.model.entity.LeasingContractEntity;
import ru.bell.carleasing.service.LeasingContractFileService;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeasingContractFileServiceImpl implements LeasingContractFileService {

    @Value("${leasing.contracts.files.path:./leasing_contracts}")
    private String contractsFilePath;

    private final ObjectMapper objectMapper;

    public void saveToFile(LeasingContractEntity leasingContractEntity) {
        try {
            Path directoryPath = Paths.get(contractsFilePath);
            Files.createDirectories(directoryPath);

            String fileName = String.format("leasing_contract_%s.json", leasingContractEntity.getLeasingContractId());

            Path filePath = directoryPath.resolve(fileName);
            Path tempFilePath = directoryPath.resolve(fileName + ".tmp");

            objectMapper.writerWithDefaultPrettyPrinter().writeValue(tempFilePath.toFile(), leasingContractEntity);

            Files.move(tempFilePath, filePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);

            log.info("Leasing contract saved to file: {}", filePath);

        }
        catch (IOException e) {
            log.error("Failed to save leasing contract to file for leasing contract ID: {}",
                leasingContractEntity.getLeasingContractId(), e);

            cleanupTempFile(leasingContractEntity.getLeasingContractId());
        }
    }

    public void cleanupTempFile(UUID contractId) {
        try {
            Path directoryPath = Paths.get(contractsFilePath);
            Path tempFilePath = directoryPath.resolve(String.format("leasing_contract_%s.json.tmp", contractId));
            Files.deleteIfExists(tempFilePath);
        }
        catch (IOException e) {
            log.warn("Failed to cleanup temp file for contract ID: {}", contractId, e);
        }
    }
}
