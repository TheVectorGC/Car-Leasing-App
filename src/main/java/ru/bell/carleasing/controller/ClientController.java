package ru.bell.carleasing.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.bell.carleasing.controller.exceptionHandler.StandardErrorResponse;
import ru.bell.carleasing.controller.exceptionHandler.ValidationErrorResponse;
import ru.bell.carleasing.model.dto.rabbitmq.ClientCreationMessage;
import ru.bell.carleasing.model.dto.rabbitmq.RabbitMQMessage;
import ru.bell.carleasing.model.dto.request.ClientRequestDto;
import ru.bell.carleasing.model.dto.request.ClientSearchRequestDto;
import ru.bell.carleasing.model.dto.ClientDto;
import ru.bell.carleasing.service.ClientService;
import ru.bell.carleasing.service.RabbitMQService;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/clients")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Client Management", description = "APIs for managing clients in the leasing system.")
public class ClientController {
    private final ClientService clientService;
    private final RabbitMQService rabbitMQService;

    @Operation(
        summary = "Create a new client",
        description = "Registers a new client in the system. Validates passport and phone number uniqueness."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "202", description = "Client creation request accepted for processing."),
        @ApiResponse(responseCode = "400", description = "Validation error in request data.",
            content = @Content(schema = @Schema(implementation = ValidationErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Client with specified passport or phone already exists.",
            content = @Content(schema = @Schema(implementation = StandardErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<Void> createClient(@Valid @RequestBody ClientRequestDto clientRequestDto) {
        log.info("Sending client creation request to RabbitMQ for passport: {}", clientRequestDto.passportNumber());

        ClientCreationMessage clientCreationMessage = new ClientCreationMessage(
            new RabbitMQMessage(UUID.randomUUID(), "CLIENT_CREATION", System.currentTimeMillis()),
            clientRequestDto
        );

        rabbitMQService.sendClientCreationMessage(clientCreationMessage);

        log.info("Client creation request sent to RabbitMQ for passport: {}", clientRequestDto.passportNumber());
        return new ResponseEntity<>(HttpStatus.ACCEPTED);
    }

    @Operation(
        summary = "Get all clients",
        description = "Retrieves a list of all clients registered in the system."
    )
    @ApiResponse(responseCode = "200", description = "List of clients retrieved successfully.")
    @GetMapping
    public ResponseEntity<List<ClientDto>> getAllClients() {
        return ResponseEntity.ok(clientService.getAllClients());
    }

    @Operation(
        summary = "Search clients",
        description = "Searches clients by full, passport number. All parameters are optional."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Search completed successfully."),
        @ApiResponse(responseCode = "400", description = "Invalid search parameters.",
            content = @Content(schema = @Schema(implementation = ValidationErrorResponse.class)))
    })
    @GetMapping("/search")
    public ResponseEntity<List<ClientDto>> searchClients(@Valid @ModelAttribute ClientSearchRequestDto clientSearchRequestDto) {
        return ResponseEntity.ok(clientService.searchClients(clientSearchRequestDto));
    }
}
