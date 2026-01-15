package com.streaming.assinaturas.infrastructure.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("!dev")  // Não carrega essa configuração no profile dev
public class RabbitMQConfig {

    @Value("${app.eventos.exchange.assinaturas}")
    private String exchange;

    @Value("${app.eventos.queue.pagamento}")
    private String pagamentoQueue;

    @Value("${app.eventos.queue.notificacao}")
    private String notificacaoQueue;

    @Bean
    public TopicExchange assinaturasExchange() {
        return new TopicExchange(exchange, true, false);
    }

    @Bean
    public Queue pagamentoQueue() {
        return QueueBuilder.durable(pagamentoQueue)
            .withArgument("x-dead-letter-exchange", exchange + ".dlx")
            .build();
    }

    @Bean
    public Queue notificacaoQueue() {
        return QueueBuilder.durable(notificacaoQueue)
            .withArgument("x-dead-letter-exchange", exchange + ".dlx")
            .build();
    }

    @Bean
    public Binding pagamentoBinding() {
        return BindingBuilder
            .bind(pagamentoQueue())
            .to(assinaturasExchange())
            .with("pagamento.#");
    }

    @Bean
    public Binding notificacaoBinding() {
        return BindingBuilder
            .bind(notificacaoQueue())
            .to(assinaturasExchange())
            .with("assinatura.#");
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}
