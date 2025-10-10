package ru.bell.carleasing.service;

import java.util.List;
import ru.bell.carleasing.model.dto.CarDto;
import ru.bell.carleasing.model.dto.ClientDto;
import ru.bell.carleasing.model.dto.response.LeasingContractResponseDto;
import ru.bell.carleasing.model.dto.response.PaymentResponseDto;
import ru.bell.carleasing.model.entity.CarEntity;
import ru.bell.carleasing.model.entity.ClientEntity;
import ru.bell.carleasing.model.entity.LeasingContractEntity;
import ru.bell.carleasing.model.entity.PaymentEntity;

public interface MappingService {
    CarDto mapToCarDto(CarEntity carEntity);
    List<CarDto> mapToCarDto(List<CarEntity> carEntities);
    ClientDto mapToClientResponseDto(ClientEntity clientEntity);
    List<ClientDto> mapToClientResponseDto(List<ClientEntity> clientEntities);
    PaymentResponseDto mapToPaymentResponseDto(PaymentEntity paymentEntity);
    List<PaymentResponseDto> mapToPaymentResponseDto(List<PaymentEntity> paymentEntities);
    LeasingContractResponseDto mapToLeasingContractResponseDto(
        LeasingContractEntity leasingContractEntity,
        List<PaymentResponseDto> paymentResponseDtos
    );
}
