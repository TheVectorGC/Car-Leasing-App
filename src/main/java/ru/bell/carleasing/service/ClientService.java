package ru.bell.carleasing.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import ru.bell.carleasing.model.dto.request.ClientRequestDto;
import ru.bell.carleasing.model.dto.request.ClientSearchRequestDto;
import ru.bell.carleasing.model.dto.response.ClientResponseDto;
import ru.bell.carleasing.model.entity.ClientEntity;

public interface ClientService {
    void createClient(ClientRequestDto clientRequestDto);
    List<ClientResponseDto> getAllClients();
    List<ClientResponseDto> searchClients(ClientSearchRequestDto clientSearchRequestDto);
    Optional<ClientEntity> getClientByClientId(UUID clientId);
}
