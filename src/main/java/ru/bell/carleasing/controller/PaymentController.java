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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.bell.carleasing.controller.exceptionHandler.StandardErrorResponse;
import ru.bell.carleasing.controller.exceptionHandler.ValidationErrorResponse;
import ru.bell.carleasing.model.dto.request.ProcessPaymentRequestDto;
import ru.bell.carleasing.model.dto.response.PaymentResponseDto;
import ru.bell.carleasing.service.LeasingApplicationService;
import ru.bell.carleasing.service.PaymentService;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/payments")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Payment Management", description = "APIs for managing payments for leasing contracts.")
public class PaymentController {
    private final PaymentService paymentService;
    private final LeasingApplicationService leasingApplicationService;

    @Operation(
        summary = "Process a payment",
        description = "Processes a payment for a leasing contract. Validates amount and contract status."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Payment processed successfully."),
        @ApiResponse(responseCode = "400", description = "Validation error or payment amount mismatch.",
            content = @Content(schema = @Schema(implementation = ValidationErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Leasing contract not found.",
            content = @Content(schema = @Schema(implementation = StandardErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Contract is already closed.",
            content = @Content(schema = @Schema(implementation = StandardErrorResponse.class)))
    })
    @PatchMapping("/process")
    public ResponseEntity<Void> processPayment(@Valid @RequestBody ProcessPaymentRequestDto processPaymentRequestDto) {
        leasingApplicationService.processPayment(processPaymentRequestDto);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Operation(
        summary = "Get payments by contract ID",
        description = "Retrieves all payments for a specific leasing contract."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Payments retrieved successfully."),
        @ApiResponse(responseCode = "404", description = "No payments found for specified contract.",
            content = @Content(schema = @Schema(implementation = StandardErrorResponse.class)))
    })
    @GetMapping("/{leasingContractId}")
    public ResponseEntity<List<PaymentResponseDto>> getPaymentsByContractId(
        @Parameter(
            description = "Unique identifier of the leasing contract",
            required = true,
            example = "229afb90-d1d5-492b-9114-d21f9901daa9"
        )
        @PathVariable UUID leasingContractId) {
        return ResponseEntity.ok(paymentService.getPaymentsByLeasingContractId(leasingContractId));
    }
}
