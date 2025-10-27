package ru.bell.carleasing.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.bell.carleasing.config.KafkaConfig;
import ru.bell.carleasing.model.dto.kafka.CarCreationMessage;
import ru.bell.carleasing.model.dto.kafka.ClientCreationMessage;
import ru.bell.carleasing.model.dto.kafka.LeasingContractCreationMessage;
import ru.bell.carleasing.service.CarService;
import ru.bell.carleasing.service.ClientService;
import ru.bell.carleasing.service.LeasingApplicationService;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaMessageListener {
    private final CarService carService;
    private final ClientService clientService;
    private final LeasingApplicationService leasingApplicationService;

    @KafkaListener(topics = KafkaConfig.CAR_CREATION_TOPIC)
    public void processCarCreationMessage(CarCreationMessage carCreationMessage) {
        log.info("Processing car creation message from Kafka");
        carService.createCar(carCreationMessage.carData());
        log.info("Successfully processed car creation message");
    }

    @KafkaListener(topics = KafkaConfig.CLIENT_CREATION_TOPIC)
    public void processClientCreationMessage(ClientCreationMessage clientCreationMessage) {
        log.info("Processing client creation message from Kafka");
        clientService.createClient(clientCreationMessage.clientData());
        log.info("Successfully processed client creation message");
    }

    @KafkaListener(topics = KafkaConfig.LEASING_CONTRACT_CREATION_TOPIC)
    public void processLeasingContractCreationMessage(LeasingContractCreationMessage leasingContractCreationMessage) {
        log.info("Processing leasing contract creation message from Kafka");
        leasingApplicationService.createLeasingContract(leasingContractCreationMessage.leasingContractData());
        log.info("Successfully processed leasing contract creation message");
    }
}