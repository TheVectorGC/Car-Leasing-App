package ru.bell.carleasing.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
public class RabbitMQConfig {

    public static final String LEASING_EXCHANGE = "leasing.exchange";
    public static final String LEASING_QUEUE = "leasing.queue";
    public static final String LEASING_DLQ = "leasing.dlq";
    public static final String LEASING_DLX = "leasing.dlx";
    public static final String LEASING_ROUTING_KEY = "leasing.routing.key";

    @Bean
    public DirectExchange leasingExchange() {
        return new DirectExchange(LEASING_EXCHANGE);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(LEASING_DLX);
    }

    @Bean
    public Queue leasingQueue() {
        return QueueBuilder.durable(LEASING_QUEUE)
            .withArgument("x-dead-letter-exchange", LEASING_DLX)
            .withArgument("x-dead-letter-routing-key", LEASING_DLQ)
            .build();
    }

    @Bean
    public Queue deadLetterQueue() {
        return new Queue(LEASING_DLQ, true);
    }

    @Bean
    public Binding leasingBinding() {
        return BindingBuilder.bind(leasingQueue())
            .to(leasingExchange())
            .with(LEASING_ROUTING_KEY);
    }

    @Bean
    public Binding deadLetterBinding() {
        return BindingBuilder.bind(deadLetterQueue())
            .to(deadLetterExchange())
            .with(LEASING_DLQ);
    }

    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(objectMapper);
        converter.setAlwaysConvertToInferredType(true);
        return converter;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, Jackson2JsonMessageConverter converter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(converter);
        rabbitTemplate.setExchange(LEASING_EXCHANGE);
        rabbitTemplate.setRoutingKey(LEASING_ROUTING_KEY);
        return rabbitTemplate;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory, Jackson2JsonMessageConverter converter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(converter);
        factory.setDefaultRequeueRejected(false);
        return factory;
    }
}