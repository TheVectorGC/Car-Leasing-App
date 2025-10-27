package ru.bell.carleasing.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import ru.bell.carleasing.config.RabbitMQConfig;
import ru.bell.carleasing.model.dto.rabbitmq.CarCreationMessage;
import ru.bell.carleasing.model.dto.rabbitmq.ClientCreationMessage;
import ru.bell.carleasing.model.dto.rabbitmq.LeasingContractCreationMessage;
import ru.bell.carleasing.service.CarService;
import ru.bell.carleasing.service.ClientService;
import ru.bell.carleasing.service.LeasingApplicationService;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitMQMessageListener {
    private final CarService carService;
    private final ClientService clientService;
    private final LeasingApplicationService leasingApplicationService;

    @RabbitListener(queues = RabbitMQConfig.LEASING_QUEUE)
    public void processCarCreationMessage(CarCreationMessage carCreationMessage) {
        log.info("Processing car creation message: {}", carCreationMessage.messageHeader().messageId());
        try {
            carService.createCar(carCreationMessage.carData());
            log.info("Successfully processed car creation message: {}", carCreationMessage.messageHeader().messageId());
        }
        catch (Exception e) {
            log.error("Failed to process car creation message: {}", carCreationMessage.messageHeader().messageId(), e);
            throw new RuntimeException("Car creation failed", e);
        }
    }

    @RabbitListener(queues = RabbitMQConfig.LEASING_QUEUE)
    public void processClientCreationMessage(ClientCreationMessage clientCreationMessage) {
        log.info("Processing client creation message: {}", clientCreationMessage.messageHeader().messageId());
        try {
            clientService.createClient(clientCreationMessage.clientData());
            log.info("Successfully processed client creation message: {}", clientCreationMessage.messageHeader().messageId());
        }
        catch (Exception e) {
            log.error("Failed to process client creation message: {}", clientCreationMessage.messageHeader().messageId(), e);
            throw new RuntimeException("Client creation failed", e);
        }
    }

    @RabbitListener(queues = RabbitMQConfig.LEASING_QUEUE)
    public void processLeasingContractCreationMessage(LeasingContractCreationMessage leasingContractCreationMessage) {
        log.info("Processing leasing contract creation message: {}", leasingContractCreationMessage.messageHeader().messageId());
        try {
            leasingApplicationService.createLeasingContract(leasingContractCreationMessage.leasingContractData());
            log.info("Successfully processed leasing contract creation message: {}", leasingContractCreationMessage.messageHeader().messageId());
        }
        catch (Exception e) {
            log.error("Failed to process leasing contract creation message: {}", leasingContractCreationMessage.messageHeader().messageId(), e);
            throw new RuntimeException("Leasing contract creation failed", e);
        }
    }
}