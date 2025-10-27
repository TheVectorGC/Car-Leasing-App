package ru.bell.carleasing.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import ru.bell.carleasing.config.RabbitMQConfig;
import ru.bell.carleasing.model.dto.rabbitmq.CarCreationMessage;
import ru.bell.carleasing.model.dto.rabbitmq.ClientCreationMessage;
import ru.bell.carleasing.model.dto.rabbitmq.LeasingContractCreationMessage;
import ru.bell.carleasing.service.RabbitMQService;

@Slf4j
@Service
@RequiredArgsConstructor
public class RabbitMQServiceImpl implements RabbitMQService {
    private final RabbitTemplate rabbitTemplate;

    @Override
    public void sendCarCreationMessage(CarCreationMessage carCreationMessage) {
        log.info("Sending car creation message to RabbitMQ: {}", carCreationMessage.messageHeader().messageId());
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.LEASING_EXCHANGE,
            RabbitMQConfig.LEASING_ROUTING_KEY,
            carCreationMessage
        );
    }

    @Override
    public void sendClientCreationMessage(ClientCreationMessage clientCreationMessage) {
        log.info("Sending client creation message to RabbitMQ: {}", clientCreationMessage.messageHeader().messageId());
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.LEASING_EXCHANGE,
            RabbitMQConfig.LEASING_ROUTING_KEY,
            clientCreationMessage
        );
    }

    @Override
    public void sendLeasingContractCreationMessage(LeasingContractCreationMessage leasingContractCreationMessage) {
        log.info("Sending leasing contract creation message to RabbitMQ: {}", leasingContractCreationMessage.messageHeader().messageId());
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.LEASING_EXCHANGE,
            RabbitMQConfig.LEASING_ROUTING_KEY,
            leasingContractCreationMessage
        );
    }
}