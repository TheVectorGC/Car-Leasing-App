package ru.bell.carleasing.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.bell.carleasing.exception.LeasingContractNotFoundException;
import ru.bell.carleasing.model.dto.response.LeasingContractResponseDto;
import ru.bell.carleasing.model.dto.response.PaymentResponseDto;
import ru.bell.carleasing.model.entity.CarEntity;
import ru.bell.carleasing.model.entity.ClientEntity;
import ru.bell.carleasing.model.entity.LeasingContractEntity;
import ru.bell.carleasing.model.entity.PaymentId;
import ru.bell.carleasing.model.enumeration.CarStatus;
import ru.bell.carleasing.model.enumeration.LeasingContractStatus;
import ru.bell.carleasing.model.enumeration.PaymentStatus;
import ru.bell.carleasing.repository.LeasingContractRepository;
import ru.bell.carleasing.service.LeasingContractFileService;
import ru.bell.carleasing.service.MappingService;
import ru.bell.carleasing.service.PaymentService;

@ExtendWith(MockitoExtension.class)
class LeasingContractServiceImplTest {

    @Mock
    private LeasingContractRepository leasingContractRepository;

    @Mock
    private PaymentService paymentService;

    @Mock
    private MappingService mappingService;

    @Mock
    private LeasingContractFileService leasingContractFileService;

    @InjectMocks
    private LeasingContractServiceImpl leasingContractService;

    private final UUID TEST_CONTRACT_ID = UUID.randomUUID();
    private final UUID TEST_CLIENT_ID = UUID.randomUUID();
    private final int TEST_TERM_MONTHS = 12;
    private final BigDecimal TEST_INITIAL_PAYMENT = new BigDecimal("5000.00");
    private final double TEST_INTEREST_RATE = 4.4;

    private ClientEntity createClientEntity() {
        return ClientEntity.builder()
            .clientId(TEST_CLIENT_ID)
            .fullName("Ivan Ivanov")
            .passportNumber("1234 567890")
            .phoneNumber("+79123456789")
            .build();
    }

    private CarEntity createCarEntity() {
        return CarEntity.builder()
            .vin("ABCDE123456789012")
            .brand("Lada")
            .model("Vesta")
            .releaseYear(2020)
            .price(new BigDecimal("25000.00"))
            .status(CarStatus.AVAILABLE)
            .build();
    }

    private LeasingContractEntity createLeasingContractEntity() {
        return LeasingContractEntity.builder()
            .leasingContractId(TEST_CONTRACT_ID)
            .client(createClientEntity())
            .car(createCarEntity())
            .termMonths(TEST_TERM_MONTHS)
            .initialPayment(TEST_INITIAL_PAYMENT)
            .interestRate(TEST_INTEREST_RATE)
            .status(LeasingContractStatus.ACTIVE)
            .build();
    }

    private PaymentResponseDto createPaymentResponseDto() {
        return new PaymentResponseDto(
            new PaymentId(TEST_CONTRACT_ID, 1),
            new BigDecimal("700.00"),
            PaymentStatus.UNPAID
        );
    }

    private LeasingContractResponseDto createLeasingContractResponseDto() {
        return new LeasingContractResponseDto(
            TEST_CONTRACT_ID,
            null,
            null,
            TEST_TERM_MONTHS,
            TEST_INITIAL_PAYMENT,
            TEST_INTEREST_RATE,
            LeasingContractStatus.ACTIVE,
            List.of(createPaymentResponseDto())
        );
    }

    @Test
    void saveLeasingContract_ShouldSaveContractAndFile() {
        LeasingContractEntity contractEntity = createLeasingContractEntity();

        leasingContractService.saveLeasingContract(contractEntity);

        verify(leasingContractRepository).save(contractEntity);
        verify(leasingContractFileService).saveToFile(contractEntity);
    }

    @Test
    void getActiveLeasingContracts_ShouldReturnActiveContracts() {
        LeasingContractEntity contractEntity = createLeasingContractEntity();
        LeasingContractResponseDto responseDto = createLeasingContractResponseDto();
        List<PaymentResponseDto> payments = List.of(createPaymentResponseDto());

        when(leasingContractRepository.findByStatus(LeasingContractStatus.ACTIVE)).thenReturn(List.of(contractEntity));
        when(paymentService.getPaymentsByLeasingContractId(TEST_CONTRACT_ID)).thenReturn(payments);
        when(mappingService.mapToLeasingContractResponseDto(contractEntity, payments)).thenReturn(responseDto);

        List<LeasingContractResponseDto> result = leasingContractService.getActiveLeasingContracts();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(leasingContractRepository).findByStatus(LeasingContractStatus.ACTIVE);
        verify(paymentService).getPaymentsByLeasingContractId(TEST_CONTRACT_ID);
        verify(mappingService).mapToLeasingContractResponseDto(contractEntity, payments);
    }

    @Test
    void getLeasingContractByLeasingContractId_WithExistingId_ShouldReturnContract() {
        LeasingContractEntity contractEntity = createLeasingContractEntity();
        LeasingContractResponseDto responseDto = createLeasingContractResponseDto();
        List<PaymentResponseDto> payments = List.of(createPaymentResponseDto());

        when(leasingContractRepository.findByLeasingContractId(TEST_CONTRACT_ID)).thenReturn(Optional.of(contractEntity));
        when(paymentService.getPaymentsByLeasingContractId(TEST_CONTRACT_ID)).thenReturn(payments);
        when(mappingService.mapToLeasingContractResponseDto(contractEntity, payments)).thenReturn(responseDto);

        LeasingContractResponseDto result = leasingContractService.getLeasingContractByLeasingContractId(TEST_CONTRACT_ID);

        assertNotNull(result);
        assertEquals(TEST_CONTRACT_ID, result.leasingContractId());
        verify(leasingContractRepository).findByLeasingContractId(TEST_CONTRACT_ID);
        verify(paymentService).getPaymentsByLeasingContractId(TEST_CONTRACT_ID);
        verify(mappingService).mapToLeasingContractResponseDto(contractEntity, payments);
    }

    @Test
    void getLeasingContractByLeasingContractId_WithNonExistingId_ShouldThrowException() {
        when(leasingContractRepository.findByLeasingContractId(TEST_CONTRACT_ID)).thenReturn(Optional.empty());

        LeasingContractNotFoundException exception = assertThrows(
            LeasingContractNotFoundException.class,
            () -> leasingContractService.getLeasingContractByLeasingContractId(TEST_CONTRACT_ID)
        );

        assertEquals("Leasing contract with ID '" + TEST_CONTRACT_ID + "' not found.", exception.getMessage());
        verify(leasingContractRepository).findByLeasingContractId(TEST_CONTRACT_ID);
        verify(paymentService, never()).getPaymentsByLeasingContractId(any());
        verify(mappingService, never()).mapToLeasingContractResponseDto(any(), anyList());
    }

    @Test
    void getLeasingContractsByClientId_WithExistingClientId_ShouldReturnContracts() {
        LeasingContractEntity contractEntity = createLeasingContractEntity();
        LeasingContractResponseDto responseDto = createLeasingContractResponseDto();
        List<PaymentResponseDto> payments = List.of(createPaymentResponseDto());

        when(leasingContractRepository.findByClientClientId(TEST_CLIENT_ID)).thenReturn(List.of(contractEntity));
        when(paymentService.getPaymentsByLeasingContractId(TEST_CONTRACT_ID)).thenReturn(payments);
        when(mappingService.mapToLeasingContractResponseDto(contractEntity, payments)).thenReturn(responseDto);

        List<LeasingContractResponseDto> result = leasingContractService.getLeasingContractsByClientId(TEST_CLIENT_ID);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(leasingContractRepository).findByClientClientId(TEST_CLIENT_ID);
        verify(paymentService).getPaymentsByLeasingContractId(TEST_CONTRACT_ID);
        verify(mappingService).mapToLeasingContractResponseDto(contractEntity, payments);
    }

    @Test
    void getLeasingContractsByClientId_WithNonExistingClientId_ShouldThrowException() {
        when(leasingContractRepository.findByClientClientId(TEST_CLIENT_ID)).thenReturn(List.of());

        LeasingContractNotFoundException exception = assertThrows(
            LeasingContractNotFoundException.class,
            () -> leasingContractService.getLeasingContractsByClientId(TEST_CLIENT_ID)
        );

        assertEquals("Leasing contract with client ID '" + TEST_CLIENT_ID + "' not found.", exception.getMessage());
        verify(leasingContractRepository).findByClientClientId(TEST_CLIENT_ID);
        verify(paymentService, never()).getPaymentsByLeasingContractId(any());
        verify(mappingService, never()).mapToLeasingContractResponseDto(any(), anyList());
    }

    @Test
    void getActiveLeasingContracts_WithNoActiveContracts_ShouldReturnEmptyList() {
        when(leasingContractRepository.findByStatus(LeasingContractStatus.ACTIVE)).thenReturn(List.of());

        List<LeasingContractResponseDto> result = leasingContractService.getActiveLeasingContracts();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(leasingContractRepository).findByStatus(LeasingContractStatus.ACTIVE);
        verify(paymentService, never()).getPaymentsByLeasingContractId(any());
        verify(mappingService, never()).mapToLeasingContractResponseDto(any(), anyList());
    }

    @Test
    void getLeasingContractsByClientId_WithMultipleContracts_ShouldReturnAll() {
        LeasingContractEntity contract1 = createLeasingContractEntity();
        LeasingContractEntity contract2 = createLeasingContractEntity();
        contract2.setLeasingContractId(UUID.randomUUID());

        LeasingContractResponseDto responseDto1 = createLeasingContractResponseDto();
        LeasingContractResponseDto responseDto2 = createLeasingContractResponseDto();

        List<PaymentResponseDto> payments = List.of(createPaymentResponseDto());

        when(leasingContractRepository.findByClientClientId(TEST_CLIENT_ID)).thenReturn(List.of(contract1, contract2));
        when(paymentService.getPaymentsByLeasingContractId(any(UUID.class))).thenReturn(payments);
        when(mappingService.mapToLeasingContractResponseDto(any(LeasingContractEntity.class), anyList()))
            .thenReturn(responseDto1, responseDto2);

        List<LeasingContractResponseDto> result = leasingContractService.getLeasingContractsByClientId(TEST_CLIENT_ID);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(leasingContractRepository).findByClientClientId(TEST_CLIENT_ID);
        verify(paymentService, times(2)).getPaymentsByLeasingContractId(any(UUID.class));
        verify(mappingService, times(2)).mapToLeasingContractResponseDto(any(LeasingContractEntity.class), anyList());
    }
}
