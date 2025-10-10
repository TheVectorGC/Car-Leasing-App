package ru.bell.carleasing.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.bell.carleasing.model.dto.CarDto;
import ru.bell.carleasing.model.dto.ClientDto;
import ru.bell.carleasing.model.dto.response.LeasingContractResponseDto;
import ru.bell.carleasing.model.dto.response.PaymentResponseDto;
import ru.bell.carleasing.model.entity.CarEntity;
import ru.bell.carleasing.model.entity.ClientEntity;
import ru.bell.carleasing.model.entity.LeasingContractEntity;
import ru.bell.carleasing.model.entity.PaymentEntity;
import ru.bell.carleasing.service.MappingService;

@Service
@RequiredArgsConstructor
public class MappingServiceImpl implements MappingService {

    @Override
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

    @Override
    public List<CarDto> mapToCarDto(List<CarEntity> carEntities) {
        return carEntities.stream()
            .map(this::mapToCarDto)
            .toList();
    }

    @Override
    public ClientDto mapToClientResponseDto(ClientEntity clientEntity) {
        return new ClientDto(
            clientEntity.getClientId(),
            clientEntity.getFullName(),
            clientEntity.getPassportNumber(),
            clientEntity.getPhoneNumber()
        );
    }

    @Override
    public List<ClientDto> mapToClientResponseDto(List<ClientEntity> clientEntities) {
        return clientEntities.stream()
            .map(this::mapToClientResponseDto)
            .toList();
    }

    @Override
    public PaymentResponseDto mapToPaymentResponseDto(PaymentEntity paymentEntity) {
        return new PaymentResponseDto(
            paymentEntity.getPaymentId(),
            paymentEntity.getAmount(),
            paymentEntity.getStatus()
        );
    }

    @Override
    public List<PaymentResponseDto> mapToPaymentResponseDto(List<PaymentEntity> paymentEntities) {
        return paymentEntities.stream()
            .map(this::mapToPaymentResponseDto)
            .toList();
    }

    @Override
    public LeasingContractResponseDto mapToLeasingContractResponseDto(
        LeasingContractEntity leasingContractEntity,
        List<PaymentResponseDto> paymentResponseDtos
    ) {
        List<PaymentResponseDto> payments = paymentResponseDtos != null
            ? paymentResponseDtos
            : List.of();

        return new LeasingContractResponseDto(
            leasingContractEntity.getLeasingContractId(),
            mapToClientResponseDto(leasingContractEntity.getClient()),
            mapToCarDto(leasingContractEntity.getCar()),
            leasingContractEntity.getTermMonths(),
            leasingContractEntity.getInitialPayment(),
            leasingContractEntity.getInterestRate(),
            leasingContractEntity.getStatus(),
            payments
        );
    }
}