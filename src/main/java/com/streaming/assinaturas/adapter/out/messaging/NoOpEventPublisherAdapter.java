package com.streaming.assinaturas.adapter.out.messaging;

import com.streaming.assinaturas.domain.event.DomainEvent;
import com.streaming.assinaturas.domain.port.out.EventPublisherPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Implementação no-op do EventPublisherPort para o profile dev.
 * Apenas loga os eventos ao invés de publicá-los no RabbitMQ.
 */
@Slf4j
@Component
@Profile("dev")
public class NoOpEventPublisherAdapter implements EventPublisherPort {

    @Override
    public void publicar(DomainEvent event) {
        log.info("[DEV] Event would be published: {}", event.getEventType());
    }

    @Override
    public void publicar(DomainEvent event, String routingKey) {
        log.info("[DEV] Event would be published: {} with routing key: {}", event.getEventType(), routingKey);
    }
}