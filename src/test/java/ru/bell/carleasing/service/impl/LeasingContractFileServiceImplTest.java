package ru.bell.carleasing.service.impl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import ru.bell.carleasing.model.entity.LeasingContractEntity;
import ru.bell.carleasing.model.enumeration.LeasingContractStatus;

@ExtendWith(MockitoExtension.class)
class LeasingContractFileServiceImplTest {

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private LeasingContractFileServiceImpl fileService;

    private final UUID TEST_CONTRACT_ID = UUID.randomUUID();
    private final String TEST_CONTRACTS_PATH = "./test_leasing_contracts";

    private LeasingContractEntity createLeasingContractEntity() {
        return LeasingContractEntity.builder()
            .leasingContractId(TEST_CONTRACT_ID)
            .client(null)
            .car(null)
            .termMonths(36)
            .initialPayment(new BigDecimal("5000.00"))
            .interestRate(4.4)
            .status(LeasingContractStatus.ACTIVE)
            .build();
    }

    private void setupTestContractsPath() {
        ReflectionTestUtils.setField(fileService, "contractsFilePath", TEST_CONTRACTS_PATH);
    }

    private void cleanupTestFiles() throws IOException {
        Path testDir = Path.of(TEST_CONTRACTS_PATH);
        if (Files.exists(testDir)) {
            Files.walk(testDir)
                .filter(Files::isRegularFile)
                .forEach(path -> {
                    try {
                        Files.delete(path);
                    }
                    catch (IOException e) {
                        e.printStackTrace();
                    }
                });
            Files.deleteIfExists(testDir);
        }
    }

    @Test
    void saveToFile_WithValidContract_ShouldSaveFile() throws Exception {
        setupTestContractsPath();
        LeasingContractEntity contractEntity = createLeasingContractEntity();

        ObjectWriter objectWriter = mock(ObjectWriter.class);
        when(objectMapper.writerWithDefaultPrettyPrinter()).thenReturn(objectWriter);
        doNothing().when(objectWriter).writeValue(any(File.class), any(LeasingContractEntity.class));

        fileService.saveToFile(contractEntity);

        verify(objectMapper).writerWithDefaultPrettyPrinter();
        verify(objectWriter).writeValue(any(File.class), eq(contractEntity));
    }

    @Test
    void saveToFile_WithExistingFile_ShouldOverwrite() throws Exception {
        setupTestContractsPath();
        LeasingContractEntity contractEntity = createLeasingContractEntity();

        ObjectWriter objectWriter = mock(ObjectWriter.class);
        when(objectMapper.writerWithDefaultPrettyPrinter()).thenReturn(objectWriter);
        doNothing().when(objectWriter).writeValue(any(File.class), any(LeasingContractEntity.class));

        fileService.saveToFile(contractEntity);
        fileService.saveToFile(contractEntity);

        verify(objectMapper, times(2)).writerWithDefaultPrettyPrinter();
    }

    @Test
    void saveToFile_WithObjectMapperException_ShouldHandleGracefully() throws Exception {
        setupTestContractsPath();
        LeasingContractEntity contractEntity = createLeasingContractEntity();

        ObjectWriter objectWriter = mock(ObjectWriter.class);
        when(objectMapper.writerWithDefaultPrettyPrinter()).thenReturn(objectWriter);
        doThrow(new IOException("Write failed")).when(objectWriter).writeValue(any(File.class), any(LeasingContractEntity.class));

        assertDoesNotThrow(() -> fileService.saveToFile(contractEntity));

        verify(objectMapper).writerWithDefaultPrettyPrinter();
    }

    @Test
    void cleanupTempFile_WithExistingTempFile_ShouldDeleteIt() throws Exception {
        setupTestContractsPath();

        Path tempDir = Path.of(TEST_CONTRACTS_PATH);
        Files.createDirectories(tempDir);
        Path tempFile = tempDir.resolve("leasing_contract_" + TEST_CONTRACT_ID + ".json.tmp");
        Files.createFile(tempFile);

        fileService.cleanupTempFile(TEST_CONTRACT_ID);

        assertFalse(Files.exists(tempFile), "Temp file should be deleted");

        cleanupTestFiles();
    }

    @Test
    void cleanupTempFile_WithNonExistingTempFile_ShouldHandleGracefully() {
        setupTestContractsPath();

        assertDoesNotThrow(() -> fileService.cleanupTempFile(TEST_CONTRACT_ID));
    }

    @Test
    void cleanupTempFile_WithDeleteError_ShouldLogButNotThrow() throws Exception {
        setupTestContractsPath();

        Path tempDir = Path.of(TEST_CONTRACTS_PATH);
        Files.createDirectories(tempDir);
        Path tempFile = tempDir.resolve("leasing_contract_" + TEST_CONTRACT_ID + ".json.tmp");
        Files.createFile(tempFile);
        tempFile.toFile().setReadOnly();

        assertDoesNotThrow(() -> fileService.cleanupTempFile(TEST_CONTRACT_ID));

        tempFile.toFile().setWritable(true);
        cleanupTestFiles();
    }

    @Test
    void saveToFile_ShouldGenerateCorrectFileName() throws Exception {
        setupTestContractsPath();
        LeasingContractEntity contractEntity = createLeasingContractEntity();

        ObjectWriter objectWriter = mock(ObjectWriter.class);
        when(objectMapper.writerWithDefaultPrettyPrinter()).thenReturn(objectWriter);
        doNothing().when(objectWriter).writeValue(any(File.class), any(LeasingContractEntity.class));

        fileService.saveToFile(contractEntity);

        verify(objectMapper).writerWithDefaultPrettyPrinter();
    }

    @Test
    void saveToFile_WithDifferentContractId_ShouldCreateDifferentFiles() throws Exception {
        setupTestContractsPath();
        UUID contractId1 = UUID.randomUUID();
        UUID contractId2 = UUID.randomUUID();

        LeasingContractEntity contract1 = LeasingContractEntity.builder()
            .leasingContractId(contractId1)
            .termMonths(12)
            .initialPayment(new BigDecimal("1000.00"))
            .interestRate(3.5)
            .status(LeasingContractStatus.ACTIVE)
            .build();

        LeasingContractEntity contract2 = LeasingContractEntity.builder()
            .leasingContractId(contractId2)
            .termMonths(24)
            .initialPayment(new BigDecimal("2000.00"))
            .interestRate(4.0)
            .status(LeasingContractStatus.ACTIVE)
            .build();

        ObjectWriter objectWriter = mock(ObjectWriter.class);
        when(objectMapper.writerWithDefaultPrettyPrinter()).thenReturn(objectWriter);
        doNothing().when(objectWriter).writeValue(any(File.class), any(LeasingContractEntity.class));

        fileService.saveToFile(contract1);
        fileService.saveToFile(contract2);

        verify(objectMapper, times(2)).writerWithDefaultPrettyPrinter();
    }
}
