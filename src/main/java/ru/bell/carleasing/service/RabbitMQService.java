package ru.bell.carleasing.service;

import ru.bell.carleasing.model.dto.rabbitmq.CarCreationMessage;
import ru.bell.carleasing.model.dto.rabbitmq.ClientCreationMessage;
import ru.bell.carleasing.model.dto.rabbitmq.LeasingContractCreationMessage;

public interface RabbitMQService {
    void sendCarCreationMessage(CarCreationMessage carCreationMessage);
    void sendClientCreationMessage(ClientCreationMessage clientCreationMessage);
    void sendLeasingContractCreationMessage(LeasingContractCreationMessage leasingContractCreationMessage);
}