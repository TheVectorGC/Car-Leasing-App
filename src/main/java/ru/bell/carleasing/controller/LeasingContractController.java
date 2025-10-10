package ru.bell.carleasing.controller;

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
import ru.bell.carleasing.model.dto.request.LeasingContractRequestDto;
import ru.bell.carleasing.model.dto.response.LeasingContractResponseDto;
import ru.bell.carleasing.service.LeasingApplicationService;
import ru.bell.carleasing.service.LeasingContractService;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/leasing-contracts")
public class LeasingContractController {
    private final LeasingContractService leasingContractService;
    private final LeasingApplicationService leasingApplicationService;

    @PostMapping
    public ResponseEntity<Void> createLeasingContract(@Valid @RequestBody LeasingContractRequestDto leasingContractRequestDto) {
        leasingApplicationService.createLeasingContract(leasingContractRequestDto);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @GetMapping("/active")
    public ResponseEntity<List<LeasingContractResponseDto>> getActiveLeasingContracts() {
        return ResponseEntity.ok(leasingContractService.getActiveLeasingContracts());
    }

    @GetMapping("/{leasingContractId}")
    public ResponseEntity<LeasingContractResponseDto> getLeasingContractByLeasingContractId(@PathVariable UUID leasingContractId) {
        return ResponseEntity.ok(leasingContractService.getLeasingContractByLeasingContractId(leasingContractId));
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<LeasingContractResponseDto>> getLeasingContractsByClientId(@PathVariable UUID clientId) {
        return ResponseEntity.ok(leasingContractService.getLeasingContractsByClientId(clientId));
    }
}
