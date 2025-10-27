package ru.bell.carleasing.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import ru.bell.carleasing.config.RabbitMQConfig;

@Slf4j
@Component
public class DeadLetterQueueListener {

    @RabbitListener(queues = RabbitMQConfig.LEASING_DLQ)
    public void processDeadLetterMessage(Object message) {
        log.error("Received message in Dead Letter Queue: {}", message);
    }
}