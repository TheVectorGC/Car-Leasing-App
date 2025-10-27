package ru.bell.carleasing.config;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitMQHealthIndicator implements HealthIndicator {
    private final RabbitTemplate rabbitTemplate;

    @Override
    public Health health() {
        try {
            rabbitTemplate.execute(channel -> {
                channel.queueDeclarePassive("leasing.queue");
                return null;
            });
            return Health.up().withDetail("message", "RabbitMQ is available").build();
        }
        catch (Exception e) {
            log.warn("RabbitMQ health check failed: {}", e.getMessage());
            return Health.down().withDetail("error", "RabbitMQ is not available: " + e.getMessage()).build();
        }
    }
}