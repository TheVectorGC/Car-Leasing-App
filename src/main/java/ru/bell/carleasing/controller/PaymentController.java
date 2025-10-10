package ru.bell.carleasing.controller;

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
import ru.bell.carleasing.model.dto.request.ProcessPaymentRequestDto;
import ru.bell.carleasing.model.dto.response.PaymentResponseDto;
import ru.bell.carleasing.service.LeasingApplicationService;
import ru.bell.carleasing.service.PaymentService;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/payments")
public class PaymentController {
    private final PaymentService paymentService;
    private final LeasingApplicationService leasingApplicationService;

    @PatchMapping("/process")
    public ResponseEntity<Void> processPayment(@Valid @RequestBody ProcessPaymentRequestDto processPaymentRequestDto) {
        leasingApplicationService.processPayment(processPaymentRequestDto);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping("/{leasingContractId}")
    public ResponseEntity<List<PaymentResponseDto>> getPaymentsByContractId(@PathVariable UUID leasingContractId) {
        return ResponseEntity.ok(paymentService.getPaymentsByLeasingContractId(leasingContractId));
    }
}
