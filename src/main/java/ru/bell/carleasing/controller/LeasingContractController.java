package ru.bell.carleasing.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.bell.carleasing.controller.exceptionHandler.StandardErrorResponse;
import ru.bell.carleasing.controller.exceptionHandler.ValidationErrorResponse;
import ru.bell.carleasing.model.dto.rabbitmq.LeasingContractCreationMessage;
import ru.bell.carleasing.model.dto.rabbitmq.RabbitMQMessage;
import ru.bell.carleasing.model.dto.request.LeasingContractRequestDto;
import ru.bell.carleasing.model.dto.response.LeasingContractResponseDto;
import ru.bell.carleasing.service.LeasingApplicationService;
import ru.bell.carleasing.service.LeasingContractService;
import ru.bell.carleasing.service.RabbitMQService;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/leasing-contracts")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Leasing Contract Management", description = "APIs for managing leasing contracts and applications.")
public class LeasingContractController {
    private final LeasingContractService leasingContractService;
    private final LeasingApplicationService leasingApplicationService;
    private final RabbitMQService rabbitMQService;

    @Operation(
        summary = "Create a new leasing contract",
        description = "Creates a new leasing contract for a client and car. Generates payment schedule automatically."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "202", description = "Leasing contract creation request accepted for processing."),
        @ApiResponse(responseCode = "400", description = "Validation error in request data.",
            content = @Content(schema = @Schema(implementation = ValidationErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Client or car not found.",
            content = @Content(schema = @Schema(implementation = StandardErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Car is already in leasing.",
            content = @Content(schema = @Schema(implementation = StandardErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<Void> createLeasingContract(@Valid @RequestBody LeasingContractRequestDto leasingContractRequestDto) {
        log.info("Sending leasing contract creation request to RabbitMQ for client: {} and car: {}",
            leasingContractRequestDto.clientId(), leasingContractRequestDto.carVin());

        LeasingContractCreationMessage leasingContractCreationMessage = new LeasingContractCreationMessage(
            new RabbitMQMessage(UUID.randomUUID(), "LEASING_CONTRACT_CREATION", System.currentTimeMillis()),
            leasingContractRequestDto
        );

        rabbitMQService.sendLeasingContractCreationMessage(leasingContractCreationMessage);

        log.info("Leasing contract creation request sent to RabbitMQ for client: {} and car: {}",
            leasingContractRequestDto.clientId(), leasingContractRequestDto.carVin());
        return new ResponseEntity<>(HttpStatus.ACCEPTED);
    }

    @Operation(
        summary = "Get active leasing contracts",
        description = "Retrieves all currently active leasing contracts with their details."
    )
    @ApiResponse(responseCode = "200", description = "Active contracts retrieved successfully.")
    @GetMapping("/active")
    public ResponseEntity<List<LeasingContractResponseDto>> getActiveLeasingContracts() {
        return ResponseEntity.ok(leasingContractService.getActiveLeasingContracts());
    }

    @Operation(
        summary = "Get leasing contract by ID",
        description = "Retrieves detailed information about a specific leasing contract including payments."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Contract details retrieved successfully."),
        @ApiResponse(responseCode = "404", description = "Leasing contract not found.",
            content = @Content(schema = @Schema(implementation = StandardErrorResponse.class)))
    })
    @GetMapping("/{leasingContractId}")
    public ResponseEntity<LeasingContractResponseDto> getLeasingContractByLeasingContractId(
        @Parameter(
            description = "Unique identifier of the leasing contract",
            required = true,
            example = "229afb90-d1d5-492b-9114-d21f9901daa9"
        )
        @PathVariable UUID leasingContractId) {
        return ResponseEntity.ok(leasingContractService.getLeasingContractByLeasingContractId(leasingContractId));
    }

    @Operation(
        summary = "Get leasing contracts by client ID",
        description = "Retrieves all leasing contracts associated with a specific client."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Client contracts retrieved successfully."),
        @ApiResponse(responseCode = "404", description = "No contracts found for specified client.",
            content = @Content(schema = @Schema(implementation = StandardErrorResponse.class)))
    })
    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<LeasingContractResponseDto>> getLeasingContractsByClientId(
        @Parameter(
            description = "Unique identifier of the client",
            required = true,
            example = "d96a1443-62cf-4554-b736-46962c298f68"
        )
        @PathVariable UUID clientId) {
        return ResponseEntity.ok(leasingContractService.getLeasingContractsByClientId(clientId));
    }
}
