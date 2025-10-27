package ru.bell.carleasing.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import ru.bell.carleasing.config.KafkaConfig;
import ru.bell.carleasing.model.dto.kafka.CarCreationMessage;
import ru.bell.carleasing.model.dto.kafka.ClientCreationMessage;
import ru.bell.carleasing.model.dto.kafka.LeasingContractCreationMessage;
import ru.bell.carleasing.service.KafkaService;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaServiceImpl implements KafkaService {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public void sendCarCreationMessage(CarCreationMessage carCreationMessage) {
        log.info("Sending car creation message to Kafka");
        kafkaTemplate.send(KafkaConfig.CAR_CREATION_TOPIC, carCreationMessage);
    }

    @Override
    public void sendClientCreationMessage(ClientCreationMessage clientCreationMessage) {
        log.info("Sending client creation message to Kafka");
        kafkaTemplate.send(KafkaConfig.CLIENT_CREATION_TOPIC, clientCreationMessage);
    }

    @Override
    public void sendLeasingContractCreationMessage(LeasingContractCreationMessage leasingContractCreationMessage) {
        log.info("Sending leasing contract creation message to Kafka");
        kafkaTemplate.send(KafkaConfig.LEASING_CONTRACT_CREATION_TOPIC, leasingContractCreationMessage);
    }
}