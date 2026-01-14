package com.streaming.assinaturas.adapter.out.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.streaming.assinaturas.domain.event.DomainEvent;
import com.streaming.assinaturas.domain.port.out.EventPublisherPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@org.springframework.context.annotation.Profile("!dev")
public class RabbitMQEventPublisherAdapter implements EventPublisherPort {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.eventos.exchange.assinaturas}")
    private String exchange;

    @Override
    public void publicar(DomainEvent event) {
        String routingKey = inferRoutingKey(event);
        publicar(event, routingKey);
    }

    @Override
    public void publicar(DomainEvent event, String routingKey) {
        try {
            String message = objectMapper.writeValueAsString(event);
            rabbitTemplate.convertAndSend(exchange, routingKey, message);
            log.info("Event published: {} to {}.{}", event.getEventType(), exchange, routingKey);
        } catch (Exception e) {
            log.error("Error publishing event: {}", event.getEventType(), e);
        }
    }

    private String inferRoutingKey(DomainEvent event) {
        return event.getEventType().toLowerCase().replace(" ", ".");
    }
}
