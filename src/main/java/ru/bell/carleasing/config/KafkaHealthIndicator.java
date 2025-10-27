package ru.bell.carleasing.config;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.ListTopicsOptions;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaHealthIndicator implements HealthIndicator {
    private final KafkaAdmin kafkaAdmin;

    @Override
    public Health health() {
        try (AdminClient adminClient = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {
            adminClient.listTopics(new ListTopicsOptions().timeoutMs(5000)).listings().get();
            return Health.up().withDetail("message", "Kafka is available").build();
        }
        catch (Exception e) {
            log.warn("Kafka health check failed: {}", e.getMessage());
            return Health.down().withDetail("error", "Kafka is not available: " + e.getMessage()).build();
        }
    }
}