package ru.bell.carleasing.service;

import ru.bell.carleasing.model.dto.request.LeasingContractRequestDto;
import ru.bell.carleasing.model.dto.request.ProcessPaymentRequestDto;

public interface LeasingApplicationService {
    void createLeasingContract(LeasingContractRequestDto leasingContractRequestDto);
    void processPayment(ProcessPaymentRequestDto processPaymentRequestDto);
}
