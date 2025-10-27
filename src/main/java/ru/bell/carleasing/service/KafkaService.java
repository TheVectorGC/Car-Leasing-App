package ru.bell.carleasing.service;

import ru.bell.carleasing.model.dto.kafka.CarCreationMessage;
import ru.bell.carleasing.model.dto.kafka.ClientCreationMessage;
import ru.bell.carleasing.model.dto.kafka.LeasingContractCreationMessage;

public interface KafkaService {
    void sendCarCreationMessage(CarCreationMessage carCreationMessage);
    void sendClientCreationMessage(ClientCreationMessage clientCreationMessage);
    void sendLeasingContractCreationMessage(LeasingContractCreationMessage leasingContractCreationMessage);
}