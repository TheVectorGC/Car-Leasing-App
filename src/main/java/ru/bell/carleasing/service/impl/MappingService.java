package ru.bell.carleasing.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.bell.carleasing.model.dto.CarDto;
import ru.bell.carleasing.model.dto.response.ClientResponseDto;
import ru.bell.carleasing.model.dto.response.LeasingContractResponseDto;
import ru.bell.carleasing.model.dto.response.PaymentResponseDto;
import ru.bell.carleasing.model.entity.CarEntity;
import ru.bell.carleasing.model.entity.ClientEntity;
import ru.bell.carleasing.model.entity.LeasingContractEntity;
import ru.bell.carleasing.model.entity.PaymentEntity;

@Service
@RequiredArgsConstructor
public class MappingService {
    public CarDto mapToCarDto(CarEntity carEntity) {
        return new CarDto(
            carEntity.getVin(),
            carEntity.getBrand(),
            carEntity.getModel(),
            carEntity.getReleaseYear(),
            carEntity.getPrice(),
            carEntity.getStatus()
        );
    }

    public List<CarDto> mapToCarDto(List<CarEntity> carEntities) {
        return carEntities.stream()
            .map(this::mapToCarDto)
            .toList();
    }

    public ClientResponseDto mapToClientResponseDto(ClientEntity clientEntity) {
        return new ClientResponseDto(
            clientEntity.getClientId(),
            clientEntity.getFullName(),
            clientEntity.getPassportNumber(),
            clientEntity.getPhoneNumber()
        );
    }

    public List<ClientResponseDto> mapToClientResponseDto(List<ClientEntity> clientEntities) {
        return clientEntities.stream()
            .map(this::mapToClientResponseDto)
            .toList();
    }

    public PaymentResponseDto mapToPaymentResponseDto(PaymentEntity paymentEntity) {
        return new PaymentResponseDto(
            paymentEntity.getPaymentId(),
            paymentEntity.getAmount(),
            paymentEntity.getStatus()
        );
    }

    public List<PaymentResponseDto> mapToPaymentResponseDto(List<PaymentEntity> paymentEntities) {
        return paymentEntities.stream()
            .map(this::mapToPaymentResponseDto)
            .toList();
    }

    public LeasingContractResponseDto mapToLeasingContractResponseDto(
        LeasingContractEntity leasingContractEntity,
        List<PaymentResponseDto> paymentResponseDtos
    ) {
        return new LeasingContractResponseDto(
            leasingContractEntity.getLeasingContractId(),
            mapToClientResponseDto(leasingContractEntity.getClient()),
            mapToCarDto(leasingContractEntity.getCar()),
            leasingContractEntity.getTermMonths(),
            leasingContractEntity.getInitialPayment(),
            leasingContractEntity.getInterestRate(),
            leasingContractEntity.getStatus(),
            paymentResponseDtos
        );
    }
}