package ru.bell.carleasing.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.carleasing.exception.PassportNumberAlreadyExistsException;
import ru.bell.carleasing.exception.PhoneNumberAlreadyExistsException;
import ru.bell.carleasing.model.dto.request.ClientRequestDto;
import ru.bell.carleasing.model.dto.request.ClientSearchRequestDto;
import ru.bell.carleasing.model.dto.ClientDto;
import ru.bell.carleasing.model.entity.ClientEntity;
import ru.bell.carleasing.repository.ClientRepository;
import ru.bell.carleasing.service.ClientService;
import ru.bell.carleasing.service.MappingService;
import ru.bell.carleasing.util.FormatUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {
    private final ClientRepository clientRepository;
    private final MappingService mappingService;

    @Override
    @Transactional
    public void createClient(ClientRequestDto clientRequestDto) {
        log.info("Creating new client with passport: {} and phone: {}.", clientRequestDto.passportNumber(), clientRequestDto.phoneNumber());

        String formattedPassportNumber = FormatUtils.formatPassportNumber(clientRequestDto.passportNumber());

        if (clientRepository.existsByPassportNumber(formattedPassportNumber)) {
            log.warn("Attempt to create client with existing passport: {}.", formattedPassportNumber);
            throw new PassportNumberAlreadyExistsException("Passport number '" + formattedPassportNumber + "' already exists.");
        }
        if (clientRepository.existsByPhoneNumber(clientRequestDto.phoneNumber())) {
            log.warn("Attempt to create client with existing phone number: {}.", clientRequestDto.phoneNumber());
            throw new PhoneNumberAlreadyExistsException("Phone number '" + clientRequestDto.phoneNumber() + "' already exists.");
        }

        ClientEntity clientEntity = ClientEntity.builder()
            .fullName(clientRequestDto.fullName().trim())
            .passportNumber(formattedPassportNumber)
            .phoneNumber(clientRequestDto.phoneNumber().trim())
            .build();

        clientRepository.save(clientEntity);
        log.info("Client created successfully with ID: {}.", clientEntity.getClientId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientDto> getAllClients() {
        log.info("Fetching all clients.");
        List<ClientDto> result = mappingService.mapToClientResponseDto(clientRepository.findAll());

        log.info("Clients retrieved: {}.", result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientDto> searchClients(ClientSearchRequestDto clientSearchRequestDto) {
        log.info("Searching clients with criteria: fullName={}, passportNumber={}.",
            clientSearchRequestDto.fullName(), FormatUtils.formatPassportNumber(clientSearchRequestDto.passportNumber()));

        if (clientSearchRequestDto.fullName() == null && clientSearchRequestDto.passportNumber() == null) {
            log.info("Empty search request, returning empty list.");
            return List.of();
        }

        List<ClientDto> result = performClientSearch(clientSearchRequestDto);

        log.info("Clients matching search criteria found: {}.", result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ClientEntity> getClientByClientId(UUID clientId) {
        log.info("Fetching client by ID: {}.", clientId);
        return clientRepository.findByClientId(clientId);
    }

    private List<ClientDto> performClientSearch(ClientSearchRequestDto clientSearchRequestDto) {
        if (clientSearchRequestDto.passportNumber() != null && clientSearchRequestDto.fullName() != null) {
            return clientRepository.findByFullNameAndPassportNumber(
                clientSearchRequestDto.fullName(),
                FormatUtils.formatPassportNumber(clientSearchRequestDto.passportNumber()))
                .map(mappingService::mapToClientResponseDto)
                .map(List::of)
                .orElse(List.of());
        }
        if (clientSearchRequestDto.passportNumber() != null) {
            return clientRepository.findByPassportNumber(FormatUtils.formatPassportNumber(clientSearchRequestDto.passportNumber()))
                .map(mappingService::mapToClientResponseDto)
                .map(List::of)
                .orElse(List.of());
        }

        if (clientSearchRequestDto.fullName() != null) {
            return mappingService.mapToClientResponseDto(clientRepository.findByFullName(clientSearchRequestDto.fullName()));
        }

        return List.of();
    }
}
