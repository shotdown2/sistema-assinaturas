package com.streaming.assinaturas.domain.event;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Classe base para eventos de domínio.
 * Eventos representam fatos que aconteceram no domínio.
 */
@Getter
public abstract class DomainEvent {

    private final UUID eventId;
    private final LocalDateTime occurredOn;
    private final String eventType;

    protected DomainEvent(String eventType) {
        this.eventId = UUID.randomUUID();
        this.occurredOn = LocalDateTime.now();
        this.eventType = eventType;
    }

    /**
     * Retorna o ID do agregado que gerou o evento.
     */
    public abstract UUID getAggregateId();
}
