package com.streaming.assinaturas.domain.port.out;

import com.streaming.assinaturas.domain.event.DomainEvent;

/**
 * Port de saída para publicação de eventos de domínio.
 * Eventos são publicados para serem consumidos assincronamente.
 */
public interface EventPublisherPort {

    /**
     * Publica um evento de domínio.
     *
     * @param event Evento a ser publicado
     */
    void publicar(DomainEvent event);

    /**
     * Publica um evento de domínio com uma routing key específica.
     *
     * @param event Evento a ser publicado
     * @param routingKey Routing key para o RabbitMQ
     */
    void publicar(DomainEvent event, String routingKey);
}
