package ru.bell.carleasing.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.bell.carleasing.model.dto.CarDto;
import ru.bell.carleasing.model.dto.ClientDto;
import ru.bell.carleasing.model.dto.response.LeasingContractResponseDto;
import ru.bell.carleasing.model.dto.response.PaymentResponseDto;
import ru.bell.carleasing.model.entity.CarEntity;
import ru.bell.carleasing.model.entity.ClientEntity;
import ru.bell.carleasing.model.entity.LeasingContractEntity;
import ru.bell.carleasing.model.entity.PaymentEntity;
import ru.bell.carleasing.model.entity.PaymentId;
import ru.bell.carleasing.model.enumeration.CarStatus;
import ru.bell.carleasing.model.enumeration.LeasingContractStatus;
import ru.bell.carleasing.model.enumeration.PaymentStatus;

@ExtendWith(MockitoExtension.class)
class MappingServiceImplTest {

    @InjectMocks
    private MappingServiceImpl mappingService;

    private final UUID TEST_CLIENT_ID = UUID.randomUUID();
    private final UUID TEST_CONTRACT_ID = UUID.randomUUID();
    private final String TEST_VIN = "ABCDE123456789012";
    private final String TEST_BRAND = "Lada";
    private final String TEST_MODEL = "Vesta";
    private final String TEST_FULL_NAME = "Ivan Ivanov";
    private final String TEST_PASSPORT = "1234 567890";
    private final String TEST_PHONE = "+79123456789";

    private CarEntity createCarEntity() {
        return CarEntity.builder()
            .vin(TEST_VIN)
            .brand(TEST_BRAND)
            .model(TEST_MODEL)
            .releaseYear(2020)
            .price(new BigDecimal("25000.00"))
            .status(CarStatus.AVAILABLE)
            .build();
    }

    private ClientEntity createClientEntity() {
        return ClientEntity.builder()
            .clientId(TEST_CLIENT_ID)
            .fullName(TEST_FULL_NAME)
            .passportNumber(TEST_PASSPORT)
            .phoneNumber(TEST_PHONE)
            .build();
    }

    private LeasingContractEntity createLeasingContractEntity() {
        return LeasingContractEntity.builder()
            .leasingContractId(TEST_CONTRACT_ID)
            .client(createClientEntity())
            .car(createCarEntity())
            .termMonths(36)
            .initialPayment(new BigDecimal("5000.00"))
            .interestRate(4.4)
            .status(LeasingContractStatus.ACTIVE)
            .build();
    }

    private PaymentEntity createPaymentEntity() {
        return PaymentEntity.builder()
            .paymentId(new PaymentId(TEST_CONTRACT_ID, 1))
            .amount(new BigDecimal("700.00"))
            .status(PaymentStatus.UNPAID)
            .build();
    }

    private PaymentResponseDto createPaymentResponseDto() {
        return new PaymentResponseDto(
            new PaymentId(TEST_CONTRACT_ID, 1),
            new BigDecimal("700.00"),
            PaymentStatus.UNPAID
        );
    }

    @Test
    void mapToCarDto_ShouldMapAllFieldsCorrectly() {
        CarEntity carEntity = createCarEntity();

        CarDto result = mappingService.mapToCarDto(carEntity);

        assertNotNull(result);
        assertEquals(TEST_VIN, result.vin());
        assertEquals(TEST_BRAND, result.brand());
        assertEquals(TEST_MODEL, result.model());
        assertEquals(2020, result.releaseYear());
        assertEquals(new BigDecimal("25000.00"), result.price());
        assertEquals(CarStatus.AVAILABLE, result.status());
    }

    @Test
    void mapToCarDto_List_ShouldMapAllEntities() {
        List<CarEntity> carEntities = List.of(createCarEntity(), createCarEntity());

        List<CarDto> result = mappingService.mapToCarDto(carEntities);

        assertNotNull(result);
        assertEquals(2, result.size());
        result.forEach(carDto -> {
            assertEquals(TEST_VIN, carDto.vin());
            assertEquals(TEST_BRAND, carDto.brand());
        });
    }

    @Test
    void mapToCarDto_WithEmptyList_ShouldReturnEmptyList() {
        List<CarDto> result = mappingService.mapToCarDto(List.of());

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void mapToClientResponseDto_ShouldMapAllFieldsCorrectly() {
        ClientEntity clientEntity = createClientEntity();

        ClientDto result = mappingService.mapToClientResponseDto(clientEntity);

        assertNotNull(result);
        assertEquals(TEST_CLIENT_ID, result.clientId());
        assertEquals(TEST_FULL_NAME, result.fullName());
        assertEquals(TEST_PASSPORT, result.passportNumber());
        assertEquals(TEST_PHONE, result.phoneNumber());
    }

    @Test
    void mapToClientResponseDto_List_ShouldMapAllEntities() {
        List<ClientEntity> clientEntities = List.of(createClientEntity(), createClientEntity());

        List<ClientDto> result = mappingService.mapToClientResponseDto(clientEntities);

        assertNotNull(result);
        assertEquals(2, result.size());
        result.forEach(clientDto -> {
            assertEquals(TEST_CLIENT_ID, clientDto.clientId());
            assertEquals(TEST_FULL_NAME, clientDto.fullName());
        });
    }

    @Test
    void mapToClientResponseDto_WithEmptyList_ShouldReturnEmptyList() {
        List<ClientDto> result = mappingService.mapToClientResponseDto(List.of());

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void mapToPaymentResponseDto_ShouldMapAllFieldsCorrectly() {
        PaymentEntity paymentEntity = createPaymentEntity();

        PaymentResponseDto result = mappingService.mapToPaymentResponseDto(paymentEntity);

        assertNotNull(result);
        assertEquals(TEST_CONTRACT_ID, result.paymentId().getLeasingContractId());
        assertEquals(1, result.paymentId().getPaymentNumber());
        assertEquals(new BigDecimal("700.00"), result.amount());
        assertEquals(PaymentStatus.UNPAID, result.status());
    }

    @Test
    void mapToPaymentResponseDto_List_ShouldMapAllEntities() {
        List<PaymentEntity> paymentEntities = List.of(createPaymentEntity(), createPaymentEntity());

        List<PaymentResponseDto> result = mappingService.mapToPaymentResponseDto(paymentEntities);

        assertNotNull(result);
        assertEquals(2, result.size());
        result.forEach(paymentDto -> {
            assertEquals(TEST_CONTRACT_ID, paymentDto.paymentId().getLeasingContractId());
            assertEquals(new BigDecimal("700.00"), paymentDto.amount());
        });
    }

    @Test
    void mapToPaymentResponseDto_WithEmptyList_ShouldReturnEmptyList() {
        List<PaymentResponseDto> result = mappingService.mapToPaymentResponseDto(List.of());

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void mapToLeasingContractResponseDto_ShouldMapAllFieldsCorrectly() {
        LeasingContractEntity contractEntity = createLeasingContractEntity();
        List<PaymentResponseDto> payments = List.of(createPaymentResponseDto());

        LeasingContractResponseDto result = mappingService.mapToLeasingContractResponseDto(contractEntity, payments);

        assertNotNull(result);
        assertEquals(TEST_CONTRACT_ID, result.leasingContractId());
        assertEquals(36, result.termMonths());
        assertEquals(new BigDecimal("5000.00"), result.initialPayment());
        assertEquals(4.4, result.interestRate());
        assertEquals(LeasingContractStatus.ACTIVE, result.status());
        assertEquals(1, result.paymentsList().size());

        assertNotNull(result.clientDto());
        assertEquals(TEST_CLIENT_ID, result.clientDto().clientId());

        assertNotNull(result.carDto());
        assertEquals(TEST_VIN, result.carDto().vin());
    }

    @Test
    void mapToLeasingContractResponseDto_WithNullPayments_ShouldUseEmptyList() {
        LeasingContractEntity contractEntity = createLeasingContractEntity();

        LeasingContractResponseDto result = mappingService.mapToLeasingContractResponseDto(contractEntity, null);

        assertNotNull(result);
        assertNotNull(result.paymentsList());
        assertTrue(result.paymentsList().isEmpty());
    }

    @Test
    void mapToLeasingContractResponseDto_WithEmptyPayments_ShouldMapCorrectly() {
        LeasingContractEntity contractEntity = createLeasingContractEntity();

        LeasingContractResponseDto result = mappingService.mapToLeasingContractResponseDto(contractEntity, List.of());

        assertNotNull(result);
        assertNotNull(result.paymentsList());
        assertTrue(result.paymentsList().isEmpty());
        assertEquals(TEST_CONTRACT_ID, result.leasingContractId());
    }

    @Test
    void mapToLeasingContractResponseDto_WithMultiplePayments_ShouldMapAllPayments() {
        LeasingContractEntity contractEntity = createLeasingContractEntity();
        List<PaymentResponseDto> payments = List.of(
            createPaymentResponseDto(),
            createPaymentResponseDto()
        );

        LeasingContractResponseDto result = mappingService.mapToLeasingContractResponseDto(contractEntity, payments);

        assertNotNull(result);
        assertEquals(2, result.paymentsList().size());
        result.paymentsList().forEach(payment -> {
            assertEquals(TEST_CONTRACT_ID, payment.paymentId().getLeasingContractId());
            assertEquals(new BigDecimal("700.00"), payment.amount());
        });
    }
}
