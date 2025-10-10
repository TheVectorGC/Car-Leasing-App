package ru.bell.carleasing.service.impl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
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
import ru.bell.carleasing.exception.CarAlreadyInLeasingException;
import ru.bell.carleasing.exception.CarNotFoundException;
import ru.bell.carleasing.exception.ClientNotFoundException;
import ru.bell.carleasing.exception.InitialPaymentExceedsCarPriceException;
import ru.bell.carleasing.exception.LeasingContractAlreadyClosedException;
import ru.bell.carleasing.exception.LeasingContractNotFoundException;
import ru.bell.carleasing.exception.PaymentAmountMismatchException;
import ru.bell.carleasing.model.dto.CarDto;
import ru.bell.carleasing.model.dto.ClientDto;
import ru.bell.carleasing.model.dto.request.LeasingContractRequestDto;
import ru.bell.carleasing.model.dto.request.ProcessPaymentRequestDto;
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
import ru.bell.carleasing.service.CarService;
import ru.bell.carleasing.service.ClientService;
import ru.bell.carleasing.service.LeasingContractService;
import ru.bell.carleasing.service.PaymentService;

@ExtendWith(MockitoExtension.class)
class LeasingApplicationServiceImplTest {

    @Mock
    private ClientService clientService;

    @Mock
    private CarService carService;

    @Mock
    private LeasingContractService leasingContractService;

    @Mock
    private PaymentService paymentService;

    @InjectMocks
    private LeasingApplicationServiceImpl leasingApplicationService;

    private final UUID TEST_CLIENT_ID = UUID.randomUUID();
    private final UUID TEST_CONTRACT_ID = UUID.randomUUID();
    private final String TEST_BRAND = "Lada";
    private final String TEST_MODEL = "Vesta";
    private final String TEST_VIN = "ABCDE123456789012";
    private final int TEST_TERM_MONTHS = 12;
    private final BigDecimal TEST_INITIAL_PAYMENT = new BigDecimal("5000.00");
    private final double TEST_INTEREST_RATE = 4.4;
    private final BigDecimal TEST_CAR_PRICE = new BigDecimal("25000.00");

    private ClientEntity createClientEntity() {
        return ClientEntity.builder()
            .clientId(TEST_CLIENT_ID)
            .fullName("Ivan Ivanov")
            .passportNumber("1234 567890")
            .phoneNumber("+79123456789")
            .build();
    }

    private CarEntity createCarEntity(CarStatus status) {
        return CarEntity.builder()
            .vin(TEST_VIN)
            .brand(TEST_BRAND)
            .model(TEST_MODEL)
            .releaseYear(2020)
            .price(TEST_CAR_PRICE)
            .status(status)
            .build();
    }

    private LeasingContractRequestDto createLeasingContractRequestDto() {
        return new LeasingContractRequestDto(
            TEST_CLIENT_ID,
            TEST_VIN,
            TEST_TERM_MONTHS,
            TEST_INITIAL_PAYMENT,
            TEST_INTEREST_RATE
        );
    }

    private LeasingContractResponseDto createLeasingContractResponseDto(LeasingContractStatus status) {
        ClientDto clientDto = new ClientDto(TEST_CLIENT_ID, "Ivan Ivanov", "1234 567890", "+79123456789");
        CarDto carDto = new CarDto(TEST_VIN, TEST_BRAND, TEST_MODEL, 2020, TEST_CAR_PRICE, CarStatus.IN_LEASING);

        return new LeasingContractResponseDto(
            TEST_CONTRACT_ID,
            clientDto,
            carDto,
            TEST_TERM_MONTHS,
            TEST_INITIAL_PAYMENT,
            TEST_INTEREST_RATE,
            status,
            List.of()
        );
    }

    private PaymentResponseDto createPaymentResponseDto(int paymentNumber, PaymentStatus status) {
        return new PaymentResponseDto(
            new PaymentId(TEST_CONTRACT_ID, paymentNumber),
            new BigDecimal("700.00"),
            status
        );
    }

    private ProcessPaymentRequestDto createProcessPaymentRequestDto(BigDecimal amount) {
        return new ProcessPaymentRequestDto(TEST_CONTRACT_ID, amount);
    }

    @Test
    void createLeasingContract_WithValidData_ShouldCreateContract() {
        LeasingContractRequestDto requestDto = createLeasingContractRequestDto();
        ClientEntity clientEntity = createClientEntity();
        CarEntity carEntity = createCarEntity(CarStatus.AVAILABLE);

        when(clientService.getClientByClientId(TEST_CLIENT_ID)).thenReturn(Optional.of(clientEntity));
        when(carService.getCarByVin(TEST_VIN)).thenReturn(Optional.of(carEntity));

        doAnswer(invocation -> {
            LeasingContractEntity entity = invocation.getArgument(0);
            entity.setLeasingContractId(TEST_CONTRACT_ID);
            return null;
        }).when(leasingContractService).saveLeasingContract(any(LeasingContractEntity.class));

        leasingApplicationService.createLeasingContract(requestDto);

        verify(clientService).getClientByClientId(TEST_CLIENT_ID);
        verify(carService).getCarByVin(TEST_VIN);
        verify(carService).saveCar(carEntity);
        verify(leasingContractService).saveLeasingContract(any(LeasingContractEntity.class));
        verify(paymentService).generateAndSavePayments(
            TEST_CONTRACT_ID,
            TEST_TERM_MONTHS,
            TEST_INITIAL_PAYMENT,
            TEST_INTEREST_RATE,
            TEST_CAR_PRICE
        );

        assertEquals(CarStatus.IN_LEASING, carEntity.getStatus());
    }

    @Test
    void createLeasingContract_WithNonExistingClient_ShouldThrowException() {
        LeasingContractRequestDto requestDto = createLeasingContractRequestDto();

        when(clientService.getClientByClientId(TEST_CLIENT_ID)).thenReturn(Optional.empty());

        ClientNotFoundException exception = assertThrows(
            ClientNotFoundException.class,
            () -> leasingApplicationService.createLeasingContract(requestDto)
        );

        assertEquals("Client with ID '" + TEST_CLIENT_ID + "' not found.", exception.getMessage());
        verify(clientService).getClientByClientId(TEST_CLIENT_ID);
        verify(carService, never()).getCarByVin(anyString());
        verify(leasingContractService, never()).saveLeasingContract(any());
    }

    @Test
    void createLeasingContract_WithNonExistingCar_ShouldThrowException() {
        LeasingContractRequestDto requestDto = createLeasingContractRequestDto();
        ClientEntity clientEntity = createClientEntity();

        when(clientService.getClientByClientId(TEST_CLIENT_ID)).thenReturn(Optional.of(clientEntity));
        when(carService.getCarByVin(TEST_VIN)).thenReturn(Optional.empty());

        CarNotFoundException exception = assertThrows(
            CarNotFoundException.class,
            () -> leasingApplicationService.createLeasingContract(requestDto)
        );

        assertEquals("Car with VIN '" + TEST_VIN + "' not found.", exception.getMessage());
        verify(clientService).getClientByClientId(TEST_CLIENT_ID);
        verify(carService).getCarByVin(TEST_VIN);
        verify(leasingContractService, never()).saveLeasingContract(any());
    }

    @Test
    void createLeasingContract_WithCarAlreadyInLeasing_ShouldThrowException() {
        LeasingContractRequestDto requestDto = createLeasingContractRequestDto();
        ClientEntity clientEntity = createClientEntity();
        CarEntity carEntity = createCarEntity(CarStatus.IN_LEASING);

        when(clientService.getClientByClientId(TEST_CLIENT_ID)).thenReturn(Optional.of(clientEntity));
        when(carService.getCarByVin(TEST_VIN)).thenReturn(Optional.of(carEntity));

        CarAlreadyInLeasingException exception = assertThrows(
            CarAlreadyInLeasingException.class,
            () -> leasingApplicationService.createLeasingContract(requestDto)
        );

        assertEquals("Car with VIN '" + TEST_VIN + "' already in leasing.", exception.getMessage());
        verify(clientService).getClientByClientId(TEST_CLIENT_ID);
        verify(carService).getCarByVin(TEST_VIN);
        verify(leasingContractService, never()).saveLeasingContract(any());
    }

    @Test
    void createLeasingContract_WithInitialPaymentExceedingCarPrice_ShouldThrowException() {
        BigDecimal excessiveInitialPayment = TEST_CAR_PRICE.add(BigDecimal.ONE);
        LeasingContractRequestDto requestDto = new LeasingContractRequestDto(
            TEST_CLIENT_ID, TEST_VIN, TEST_TERM_MONTHS, excessiveInitialPayment, TEST_INTEREST_RATE
        );
        ClientEntity clientEntity = createClientEntity();
        CarEntity carEntity = createCarEntity(CarStatus.AVAILABLE);

        when(clientService.getClientByClientId(TEST_CLIENT_ID)).thenReturn(Optional.of(clientEntity));
        when(carService.getCarByVin(TEST_VIN)).thenReturn(Optional.of(carEntity));

        InitialPaymentExceedsCarPriceException exception = assertThrows(
            InitialPaymentExceedsCarPriceException.class,
            () -> leasingApplicationService.createLeasingContract(requestDto)
        );

        assertEquals("Initial payment cannot exceed the total car price.", exception.getMessage());
        verify(clientService).getClientByClientId(TEST_CLIENT_ID);
        verify(carService).getCarByVin(TEST_VIN);
        verify(leasingContractService, never()).saveLeasingContract(any());
    }

    @Test
    void createLeasingContract_WithZeroInitialPayment_ShouldCreateContract() {
        BigDecimal zeroInitialPayment = BigDecimal.ZERO;
        LeasingContractRequestDto requestDto = new LeasingContractRequestDto(
            TEST_CLIENT_ID, TEST_VIN, TEST_TERM_MONTHS, zeroInitialPayment, TEST_INTEREST_RATE
        );
        ClientEntity clientEntity = createClientEntity();
        CarEntity carEntity = createCarEntity(CarStatus.AVAILABLE);

        when(clientService.getClientByClientId(TEST_CLIENT_ID)).thenReturn(Optional.of(clientEntity));
        when(carService.getCarByVin(TEST_VIN)).thenReturn(Optional.of(carEntity));

        doAnswer(invocation -> {
            LeasingContractEntity entity = invocation.getArgument(0);
            entity.setLeasingContractId(TEST_CONTRACT_ID);
            return null;
        }).when(leasingContractService).saveLeasingContract(any(LeasingContractEntity.class));

        assertDoesNotThrow(() -> leasingApplicationService.createLeasingContract(requestDto));

        verify(clientService).getClientByClientId(TEST_CLIENT_ID);
        verify(carService).getCarByVin(TEST_VIN);
        verify(leasingContractService).saveLeasingContract(any(LeasingContractEntity.class));
        verify(paymentService).generateAndSavePayments(any(), anyInt(), any(), anyDouble(), any());
    }

    @Test
    void processPayment_WithValidPayment_ShouldProcessSuccessfully() {
        BigDecimal paymentAmount = new BigDecimal("700.00");
        ProcessPaymentRequestDto requestDto = createProcessPaymentRequestDto(paymentAmount);
        LeasingContractResponseDto contractResponse = createLeasingContractResponseDto(LeasingContractStatus.ACTIVE);
        PaymentResponseDto unpaidPayment = createPaymentResponseDto(1, PaymentStatus.UNPAID);
        PaymentResponseDto nextUnpaidPayment = createPaymentResponseDto(2, PaymentStatus.UNPAID);

        when(leasingContractService.getLeasingContractByLeasingContractId(TEST_CONTRACT_ID)).thenReturn(contractResponse);
        when(paymentService.getPaymentsByLeasingContractId(TEST_CONTRACT_ID)).thenReturn(List.of(unpaidPayment, nextUnpaidPayment));

        leasingApplicationService.processPayment(requestDto);

        verify(leasingContractService).getLeasingContractByLeasingContractId(TEST_CONTRACT_ID);
        verify(paymentService).getPaymentsByLeasingContractId(TEST_CONTRACT_ID);
        verify(paymentService).savePayment(any(PaymentEntity.class));
        verify(leasingContractService, never()).saveLeasingContract(any(LeasingContractEntity.class));
    }

    @Test
    void processPayment_WithLastPayment_ShouldCloseContract() {
        BigDecimal paymentAmount = new BigDecimal("700.00");
        ProcessPaymentRequestDto requestDto = createProcessPaymentRequestDto(paymentAmount);
        LeasingContractResponseDto contractResponse = createLeasingContractResponseDto(LeasingContractStatus.ACTIVE);
        PaymentResponseDto lastUnpaidPayment = createPaymentResponseDto(3, PaymentStatus.UNPAID);
        PaymentResponseDto paidPayment1 = createPaymentResponseDto(1, PaymentStatus.PAID);
        PaymentResponseDto paidPayment2 = createPaymentResponseDto(2, PaymentStatus.PAID);

        when(leasingContractService.getLeasingContractByLeasingContractId(TEST_CONTRACT_ID)).thenReturn(contractResponse);
        when(paymentService.getPaymentsByLeasingContractId(TEST_CONTRACT_ID))
            .thenReturn(List.of(paidPayment1, paidPayment2, lastUnpaidPayment));
        when(clientService.getClientByClientId(any(UUID.class))).thenReturn(Optional.of(createClientEntity()));
        when(carService.getCarByVin(anyString())).thenReturn(Optional.of(createCarEntity(CarStatus.IN_LEASING)));

        leasingApplicationService.processPayment(requestDto);

        verify(leasingContractService).getLeasingContractByLeasingContractId(TEST_CONTRACT_ID);
        verify(paymentService).getPaymentsByLeasingContractId(TEST_CONTRACT_ID);
        verify(paymentService).savePayment(any(PaymentEntity.class));
        verify(leasingContractService).saveLeasingContract(any(LeasingContractEntity.class));
        verify(carService).saveCar(any(CarEntity.class));
    }

    @Test
    void processPayment_WithClosedContract_ShouldThrowException() {
        ProcessPaymentRequestDto requestDto = createProcessPaymentRequestDto(new BigDecimal("700.00"));
        LeasingContractResponseDto closedContractResponse = createLeasingContractResponseDto(LeasingContractStatus.CLOSED);

        when(leasingContractService.getLeasingContractByLeasingContractId(TEST_CONTRACT_ID)).thenReturn(closedContractResponse);

        LeasingContractAlreadyClosedException exception = assertThrows(
            LeasingContractAlreadyClosedException.class,
            () -> leasingApplicationService.processPayment(requestDto)
        );

        assertTrue(exception.getMessage().contains("already closed"));
        verify(leasingContractService).getLeasingContractByLeasingContractId(TEST_CONTRACT_ID);
        verify(paymentService, never()).getPaymentsByLeasingContractId(any());
    }

    @Test
    void processPayment_WithNoPayments_ShouldThrowException() {
        ProcessPaymentRequestDto requestDto = createProcessPaymentRequestDto(new BigDecimal("700.00"));
        LeasingContractResponseDto contractResponse = createLeasingContractResponseDto(LeasingContractStatus.ACTIVE);

        when(leasingContractService.getLeasingContractByLeasingContractId(TEST_CONTRACT_ID)).thenReturn(contractResponse);
        when(paymentService.getPaymentsByLeasingContractId(TEST_CONTRACT_ID)).thenReturn(List.of());

        LeasingContractNotFoundException exception = assertThrows(
            LeasingContractNotFoundException.class,
            () -> leasingApplicationService.processPayment(requestDto)
        );

        assertTrue(exception.getMessage().contains("No payments found"));
        verify(leasingContractService).getLeasingContractByLeasingContractId(TEST_CONTRACT_ID);
        verify(paymentService).getPaymentsByLeasingContractId(TEST_CONTRACT_ID);
    }

    @Test
    void processPayment_WithAllPaymentsPaid_ShouldThrowException() {
        ProcessPaymentRequestDto requestDto = createProcessPaymentRequestDto(new BigDecimal("700.00"));
        LeasingContractResponseDto contractResponse = createLeasingContractResponseDto(LeasingContractStatus.ACTIVE);
        PaymentResponseDto paidPayment1 = createPaymentResponseDto(1, PaymentStatus.PAID);
        PaymentResponseDto paidPayment2 = createPaymentResponseDto(2, PaymentStatus.PAID);

        when(leasingContractService.getLeasingContractByLeasingContractId(TEST_CONTRACT_ID)).thenReturn(contractResponse);
        when(paymentService.getPaymentsByLeasingContractId(TEST_CONTRACT_ID)).thenReturn(List.of(paidPayment1, paidPayment2));

        LeasingContractAlreadyClosedException exception = assertThrows(
            LeasingContractAlreadyClosedException.class,
            () -> leasingApplicationService.processPayment(requestDto)
        );

        assertTrue(exception.getMessage().contains("already paid") || exception.getMessage().contains("all payments"));
        verify(leasingContractService).getLeasingContractByLeasingContractId(TEST_CONTRACT_ID);
        verify(paymentService).getPaymentsByLeasingContractId(TEST_CONTRACT_ID);
    }

    @Test
    void processPayment_WithIncorrectAmount_ShouldThrowException() {
        BigDecimal expectedAmount = new BigDecimal("700.00");
        BigDecimal incorrectAmount = new BigDecimal("600.00");
        ProcessPaymentRequestDto requestDto = createProcessPaymentRequestDto(incorrectAmount);
        LeasingContractResponseDto contractResponse = createLeasingContractResponseDto(LeasingContractStatus.ACTIVE);
        PaymentResponseDto unpaidPayment = createPaymentResponseDto(1, PaymentStatus.UNPAID);

        when(leasingContractService.getLeasingContractByLeasingContractId(TEST_CONTRACT_ID)).thenReturn(contractResponse);
        when(paymentService.getPaymentsByLeasingContractId(TEST_CONTRACT_ID)).thenReturn(List.of(unpaidPayment));

        PaymentAmountMismatchException exception = assertThrows(
            PaymentAmountMismatchException.class,
            () -> leasingApplicationService.processPayment(requestDto)
        );

        assertTrue(exception.getMessage().contains("Invalid payment amount"));
        assertTrue(exception.getMessage().contains(expectedAmount.toPlainString()));
        assertTrue(exception.getMessage().contains(incorrectAmount.toPlainString()));
        verify(leasingContractService).getLeasingContractByLeasingContractId(TEST_CONTRACT_ID);
        verify(paymentService).getPaymentsByLeasingContractId(TEST_CONTRACT_ID);
        verify(paymentService, never()).savePayment(any());
    }

    @Test
    void processPayment_WithExactAmount_ShouldProcessSuccessfully() {
        BigDecimal exactAmount = new BigDecimal("700.00");
        ProcessPaymentRequestDto requestDto = createProcessPaymentRequestDto(exactAmount);
        LeasingContractResponseDto contractResponse = createLeasingContractResponseDto(LeasingContractStatus.ACTIVE);
        PaymentResponseDto unpaidPayment = createPaymentResponseDto(1, PaymentStatus.UNPAID);
        PaymentResponseDto nextUnpaidPayment = createPaymentResponseDto(2, PaymentStatus.UNPAID);

        when(leasingContractService.getLeasingContractByLeasingContractId(TEST_CONTRACT_ID)).thenReturn(contractResponse);
        when(paymentService.getPaymentsByLeasingContractId(TEST_CONTRACT_ID)).thenReturn(List.of(unpaidPayment, nextUnpaidPayment));

        assertDoesNotThrow(() -> leasingApplicationService.processPayment(requestDto));

        verify(leasingContractService).getLeasingContractByLeasingContractId(TEST_CONTRACT_ID);
        verify(paymentService).getPaymentsByLeasingContractId(TEST_CONTRACT_ID);
        verify(paymentService).savePayment(any(PaymentEntity.class));
    }

    @Test
    void closeLeasingContract_ShouldUpdateContractAndCarStatus() {
        LeasingContractResponseDto contractResponse = createLeasingContractResponseDto(LeasingContractStatus.ACTIVE);
        ClientEntity clientEntity = createClientEntity();
        CarEntity carEntity = createCarEntity(CarStatus.IN_LEASING);

        when(clientService.getClientByClientId(any(UUID.class))).thenReturn(Optional.of(clientEntity));
        when(carService.getCarByVin(anyString())).thenReturn(Optional.of(carEntity));

        leasingApplicationService.closeLeasingContract(contractResponse);

        verify(clientService).getClientByClientId(any(UUID.class));
        verify(carService).getCarByVin(anyString());
        verify(leasingContractService).saveLeasingContract(any(LeasingContractEntity.class));
        verify(carService).saveCar(carEntity);

        assertEquals(CarStatus.AVAILABLE, carEntity.getStatus());
    }

    @Test
    void closeLeasingContract_WithNonExistingClient_ShouldThrowException() {
        LeasingContractResponseDto contractResponse = createLeasingContractResponseDto(LeasingContractStatus.ACTIVE);

        when(clientService.getClientByClientId(any(UUID.class))).thenReturn(Optional.empty());

        ClientNotFoundException exception = assertThrows(
            ClientNotFoundException.class,
            () -> leasingApplicationService.closeLeasingContract(contractResponse)
        );

        assertTrue(exception.getMessage().contains("Client with ID"));
        verify(clientService).getClientByClientId(any(UUID.class));
        verify(carService, never()).getCarByVin(anyString());
    }

    @Test
    void closeLeasingContract_WithNonExistingCar_ShouldThrowException() {
        LeasingContractResponseDto contractResponse = createLeasingContractResponseDto(LeasingContractStatus.ACTIVE);
        ClientEntity clientEntity = createClientEntity();

        when(clientService.getClientByClientId(any(UUID.class))).thenReturn(Optional.of(clientEntity));
        when(carService.getCarByVin(anyString())).thenReturn(Optional.empty());

        CarNotFoundException exception = assertThrows(
            CarNotFoundException.class,
            () -> leasingApplicationService.closeLeasingContract(contractResponse)
        );

        assertTrue(exception.getMessage().contains("Car with VIN"));
        verify(clientService).getClientByClientId(any(UUID.class));
        verify(carService).getCarByVin(anyString());
        verify(leasingContractService, never()).saveLeasingContract(any());
    }

    @Test
    void processPayment_WithMultipleUnpaidPayments_ShouldProcessFirstUnpaid() {
        BigDecimal paymentAmount = new BigDecimal("700.00");
        ProcessPaymentRequestDto requestDto = createProcessPaymentRequestDto(paymentAmount);
        LeasingContractResponseDto contractResponse = createLeasingContractResponseDto(LeasingContractStatus.ACTIVE);

        PaymentResponseDto paidPayment = createPaymentResponseDto(1, PaymentStatus.PAID);
        PaymentResponseDto unpaidPayment1 = createPaymentResponseDto(2, PaymentStatus.UNPAID);
        PaymentResponseDto unpaidPayment2 = createPaymentResponseDto(3, PaymentStatus.UNPAID);

        when(leasingContractService.getLeasingContractByLeasingContractId(TEST_CONTRACT_ID)).thenReturn(contractResponse);
        when(paymentService.getPaymentsByLeasingContractId(TEST_CONTRACT_ID))
            .thenReturn(List.of(paidPayment, unpaidPayment2, unpaidPayment1));

        leasingApplicationService.processPayment(requestDto);

        verify(paymentService).savePayment(argThat(payment ->
            payment.getPaymentId().getPaymentNumber() == 2
        ));
    }

    @Test
    void createLeasingContract_ShouldSetCorrectContractStatus() {
        LeasingContractRequestDto requestDto = createLeasingContractRequestDto();
        ClientEntity clientEntity = createClientEntity();
        CarEntity carEntity = createCarEntity(CarStatus.AVAILABLE);

        when(clientService.getClientByClientId(TEST_CLIENT_ID)).thenReturn(Optional.of(clientEntity));
        when(carService.getCarByVin(TEST_VIN)).thenReturn(Optional.of(carEntity));

        doAnswer(invocation -> {
            LeasingContractEntity entity = invocation.getArgument(0);
            assertEquals(LeasingContractStatus.ACTIVE, entity.getStatus());
            entity.setLeasingContractId(TEST_CONTRACT_ID);
            return null;
        }).when(leasingContractService).saveLeasingContract(any(LeasingContractEntity.class));

        leasingApplicationService.createLeasingContract(requestDto);

        verify(leasingContractService).saveLeasingContract(any(LeasingContractEntity.class));
    }
}