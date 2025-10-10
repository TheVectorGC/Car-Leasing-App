package ru.bell.carleasing.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.bell.carleasing.exception.PassportNumberAlreadyExistsException;
import ru.bell.carleasing.exception.PhoneNumberAlreadyExistsException;
import ru.bell.carleasing.model.dto.ClientDto;
import ru.bell.carleasing.model.dto.request.ClientRequestDto;
import ru.bell.carleasing.model.dto.request.ClientSearchRequestDto;
import ru.bell.carleasing.model.entity.ClientEntity;
import ru.bell.carleasing.repository.ClientRepository;
import ru.bell.carleasing.service.MappingService;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private MappingService mappingService;

    @InjectMocks
    private ClientServiceImpl clientService;

    private final UUID TEST_CLIENT_ID = UUID.randomUUID();
    private final String TEST_FULL_NAME = "Ivan Ivanov";
    private final String TEST_PASSPORT = "1234567890";
    private final String TEST_FORMATTED_PASSPORT = "1234 567890";
    private final String TEST_PHONE = "+79123456789";

    private ClientRequestDto createClientRequestDto() {
        return new ClientRequestDto(TEST_FULL_NAME, TEST_PASSPORT, TEST_PHONE);
    }

    private ClientEntity createClientEntity() {
        return ClientEntity.builder()
            .clientId(TEST_CLIENT_ID)
            .fullName(TEST_FULL_NAME)
            .passportNumber(TEST_FORMATTED_PASSPORT)
            .phoneNumber(TEST_PHONE)
            .build();
    }

    private ClientDto createClientDto() {
        return new ClientDto(TEST_CLIENT_ID, TEST_FULL_NAME, TEST_FORMATTED_PASSPORT, TEST_PHONE);
    }

    @Test
    void createClient_WithValidData_ShouldSaveClient() {
        ClientRequestDto requestDto = createClientRequestDto();
        when(clientRepository.existsByPassportNumber(TEST_FORMATTED_PASSPORT)).thenReturn(false);
        when(clientRepository.existsByPhoneNumber(TEST_PHONE)).thenReturn(false);

        clientService.createClient(requestDto);

        verify(clientRepository).existsByPassportNumber(TEST_FORMATTED_PASSPORT);
        verify(clientRepository).existsByPhoneNumber(TEST_PHONE);
        verify(clientRepository).save(any(ClientEntity.class));
    }

    @Test
    void createClient_WithExistingPassport_ShouldThrowException() {
        ClientRequestDto requestDto = createClientRequestDto();
        when(clientRepository.existsByPassportNumber(TEST_FORMATTED_PASSPORT)).thenReturn(true);

        PassportNumberAlreadyExistsException exception = assertThrows(
            PassportNumberAlreadyExistsException.class,
            () -> clientService.createClient(requestDto)
        );

        assertEquals("Passport number '" + TEST_FORMATTED_PASSPORT + "' already exists.", exception.getMessage());
        verify(clientRepository, never()).save(any(ClientEntity.class));
    }

    @Test
    void createClient_WithExistingPhone_ShouldThrowException() {
        ClientRequestDto requestDto = createClientRequestDto();
        when(clientRepository.existsByPassportNumber(TEST_FORMATTED_PASSPORT)).thenReturn(false);
        when(clientRepository.existsByPhoneNumber(TEST_PHONE)).thenReturn(true);

        PhoneNumberAlreadyExistsException exception = assertThrows(
            PhoneNumberAlreadyExistsException.class,
            () -> clientService.createClient(requestDto)
        );

        assertEquals("Phone number '" + TEST_PHONE + "' already exists.", exception.getMessage());
        verify(clientRepository, never()).save(any(ClientEntity.class));
    }

    @Test
    void getAllClients_ShouldReturnAllClients() {
        ClientEntity clientEntity = createClientEntity();
        ClientDto clientDto = createClientDto();

        when(clientRepository.findAll()).thenReturn(List.of(clientEntity));
        when(mappingService.mapToClientResponseDto(List.of(clientEntity))).thenReturn(List.of(clientDto));

        List<ClientDto> result = clientService.getAllClients();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(TEST_CLIENT_ID, result.get(0).clientId());
        verify(clientRepository).findAll();
        verify(mappingService).mapToClientResponseDto(List.of(clientEntity));
    }

    @Test
    void getClientByClientId_WithExistingId_ShouldReturnClient() {
        ClientEntity clientEntity = createClientEntity();
        when(clientRepository.findByClientId(TEST_CLIENT_ID)).thenReturn(Optional.of(clientEntity));

        Optional<ClientEntity> result = clientService.getClientByClientId(TEST_CLIENT_ID);

        assertTrue(result.isPresent());
        assertEquals(TEST_CLIENT_ID, result.get().getClientId());
        verify(clientRepository).findByClientId(TEST_CLIENT_ID);
    }

    @Test
    void getClientByClientId_WithNonExistingId_ShouldReturnEmpty() {
        when(clientRepository.findByClientId(TEST_CLIENT_ID)).thenReturn(Optional.empty());

        Optional<ClientEntity> result = clientService.getClientByClientId(TEST_CLIENT_ID);

        assertTrue(result.isEmpty());
        verify(clientRepository).findByClientId(TEST_CLIENT_ID);
    }

    @Test
    void searchClients_WithPassportNumber_ShouldReturnClient() {
        ClientSearchRequestDto searchDto = new ClientSearchRequestDto(null, TEST_PASSPORT);
        ClientEntity clientEntity = createClientEntity();
        ClientDto clientDto = createClientDto();

        when(clientRepository.findByPassportNumber(TEST_FORMATTED_PASSPORT)).thenReturn(Optional.of(clientEntity));
        when(mappingService.mapToClientResponseDto(clientEntity)).thenReturn(clientDto);

        List<ClientDto> result = clientService.searchClients(searchDto);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(TEST_CLIENT_ID, result.get(0).clientId());
        verify(clientRepository).findByPassportNumber(TEST_FORMATTED_PASSPORT);
    }

    @Test
    void searchClients_WithFullName_ShouldReturnClients() {
        ClientSearchRequestDto searchDto = new ClientSearchRequestDto(TEST_FULL_NAME, null);
        ClientEntity clientEntity = createClientEntity();
        ClientDto clientDto = createClientDto();

        when(clientRepository.findByFullName(TEST_FULL_NAME)).thenReturn(List.of(clientEntity));
        when(mappingService.mapToClientResponseDto(List.of(clientEntity))).thenReturn(List.of(clientDto));

        List<ClientDto> result = clientService.searchClients(searchDto);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(TEST_FULL_NAME, result.get(0).fullName());
        verify(clientRepository).findByFullName(TEST_FULL_NAME);
    }

    @Test
    void searchClients_WithFullNameAndPassport_ShouldReturnClient() {
        ClientSearchRequestDto searchDto = new ClientSearchRequestDto(TEST_FULL_NAME, TEST_PASSPORT);
        ClientEntity clientEntity = createClientEntity();
        ClientDto clientDto = createClientDto();

        when(clientRepository.findByFullNameAndPassportNumber(TEST_FULL_NAME, TEST_FORMATTED_PASSPORT))
            .thenReturn(Optional.of(clientEntity));
        when(mappingService.mapToClientResponseDto(clientEntity)).thenReturn(clientDto);

        List<ClientDto> result = clientService.searchClients(searchDto);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(TEST_CLIENT_ID, result.get(0).clientId());
        verify(clientRepository).findByFullNameAndPassportNumber(TEST_FULL_NAME, TEST_FORMATTED_PASSPORT);
    }

    @Test
    void searchClients_WithPassportNotFound_ShouldReturnEmptyList() {
        ClientSearchRequestDto searchDto = new ClientSearchRequestDto(null, TEST_PASSPORT);
        when(clientRepository.findByPassportNumber(TEST_FORMATTED_PASSPORT)).thenReturn(Optional.empty());

        List<ClientDto> result = clientService.searchClients(searchDto);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(clientRepository).findByPassportNumber(TEST_FORMATTED_PASSPORT);
    }

    @Test
    void searchClients_WithFullNameNotFound_ShouldReturnEmptyList() {
        ClientSearchRequestDto searchDto = new ClientSearchRequestDto(TEST_FULL_NAME, null);
        when(clientRepository.findByFullName(TEST_FULL_NAME)).thenReturn(List.of());

        List<ClientDto> result = clientService.searchClients(searchDto);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(clientRepository).findByFullName(TEST_FULL_NAME);
    }

    @Test
    void searchClients_WithEmptyCriteria_ShouldReturnEmptyList() {
        ClientSearchRequestDto searchDto = new ClientSearchRequestDto(null, null);

        List<ClientDto> result = clientService.searchClients(searchDto);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(clientRepository, never()).findByPassportNumber(anyString());
        verify(clientRepository, never()).findByFullName(anyString());
    }

    @Test
    void createClient_ShouldFormatPassportNumber() {
        ClientRequestDto requestDto = createClientRequestDto();
        when(clientRepository.existsByPassportNumber(TEST_FORMATTED_PASSPORT)).thenReturn(false);
        when(clientRepository.existsByPhoneNumber(TEST_PHONE)).thenReturn(false);

        clientService.createClient(requestDto);

        verify(clientRepository).existsByPassportNumber(TEST_FORMATTED_PASSPORT);
        verify(clientRepository).existsByPhoneNumber(TEST_PHONE);
    }

    @Test
    void searchClients_ShouldFormatPassportNumber() {
        ClientSearchRequestDto searchDto = new ClientSearchRequestDto(null, TEST_PASSPORT);
        ClientEntity clientEntity = createClientEntity();
        ClientDto clientDto = createClientDto();

        when(clientRepository.findByPassportNumber(TEST_FORMATTED_PASSPORT))
            .thenReturn(Optional.of(clientEntity));
        when(mappingService.mapToClientResponseDto(clientEntity)).thenReturn(clientDto);

        List<ClientDto> result = clientService.searchClients(searchDto);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(clientRepository).findByPassportNumber(TEST_FORMATTED_PASSPORT);
    }
}