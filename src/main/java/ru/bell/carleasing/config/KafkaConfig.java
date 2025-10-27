package ru.bell.carleasing.config;

import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    public static final String CAR_CREATION_TOPIC = "car-creation-topic";
    public static final String CLIENT_CREATION_TOPIC = "client-creation-topic";
    public static final String LEASING_CONTRACT_CREATION_TOPIC = "leasing-contract-creation-topic";

    @Bean
    public KafkaAdmin kafkaAdmin() {
        Map<String, Object> configs = new HashMap<>();
        configs.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        return new KafkaAdmin(configs);
    }

    @Bean
    public NewTopic carCreationTopic() {
        return TopicBuilder.name(CAR_CREATION_TOPIC)
            .partitions(3)
            .replicas(1)
            .build();
    }

    @Bean
    public NewTopic clientCreationTopic() {
        return TopicBuilder.name(CLIENT_CREATION_TOPIC)
            .partitions(3)
            .replicas(1)
            .build();
    }

    @Bean
    public NewTopic leasingContractCreationTopic() {
        return TopicBuilder.name(LEASING_CONTRACT_CREATION_TOPIC)
            .partitions(3)
            .replicas(1)
            .build();
    }
}