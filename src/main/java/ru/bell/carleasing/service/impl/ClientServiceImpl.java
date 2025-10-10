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
import ru.bell.carleasing.model.dto.response.ClientResponseDto;
import ru.bell.carleasing.model.entity.ClientEntity;
import ru.bell.carleasing.repository.ClientRepository;
import ru.bell.carleasing.service.ClientService;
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
        String formattedPassportNumber = FormatUtils.formatPassportNumber(clientRequestDto.passportNumber());

        if (clientRepository.existsByPassportNumber(clientRequestDto.passportNumber())) {
            throw new PassportNumberAlreadyExistsException("Passport number '" + formattedPassportNumber + "' already exists.");
        }
        if (clientRepository.existsByPhoneNumber(clientRequestDto.phoneNumber())) {
            throw new PhoneNumberAlreadyExistsException("Phone number '" + clientRequestDto.phoneNumber() + "' already exists.");
        }

        ClientEntity clientEntity = new ClientEntity(
            UUID.randomUUID(),
            clientRequestDto.fullName(),
            formattedPassportNumber,
            clientRequestDto.phoneNumber()
        );

        clientRepository.save(clientEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientResponseDto> getAllClients() {
        return mappingService.mapToClientResponseDto(clientRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientResponseDto> searchClients(ClientSearchRequestDto clientSearchRequestDto) {
        if (clientSearchRequestDto.fullName() == null && clientSearchRequestDto.passportNumber() == null) {
            return List.of();
        }

        if (clientSearchRequestDto.passportNumber() != null) {
            return clientRepository.findByPassportNumber(clientSearchRequestDto.passportNumber())
                .map(mappingService::mapToClientResponseDto)
                .map(List::of)
                .orElse(List.of());
        }

        return mappingService.mapToClientResponseDto(clientRepository.findByFullName(clientSearchRequestDto.fullName()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ClientEntity> getClientByClientId(UUID clientId) {
        return clientRepository.findByClientId(clientId);
    }
}
