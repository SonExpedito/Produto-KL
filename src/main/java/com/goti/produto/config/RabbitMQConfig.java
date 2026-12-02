package com.goti.produto.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String VENDA_EXCHANGE = "venda.exchange";
    public static final String FILA_SOLICITACAO = "venda.solicitacao.fila";
    public static final String ROUTING_KEY_SOLICITACAO = "venda.comando.solicitar";

    public static final String FILA_RESPOSTA = "venda.resposta.fila";
    public static final String ROUTING_KEY_RESPOSTA = "venda.evento.processado";

    @Bean
    public DirectExchange vendaExchange() {
        return new DirectExchange(VENDA_EXCHANGE);
    }

    @Bean
    public Queue filaSolicitacao() {
        return QueueBuilder.durable(FILA_SOLICITACAO).build();
    }

    @Bean
    public Queue filaResposta() {
        return QueueBuilder.durable(FILA_RESPOSTA).build();
    }

    @Bean
    public Binding bindingSolicitacao(@org.springframework.beans.factory.annotation.Qualifier("filaSolicitacao") Queue filaSolicitacao, DirectExchange vendaExchange) {
        return BindingBuilder.bind(filaSolicitacao).to(vendaExchange).with(ROUTING_KEY_SOLICITACAO);
    }

    @Bean
    public Binding bindingResposta(@org.springframework.beans.factory.annotation.Qualifier("filaResposta") Queue filaResposta, DirectExchange vendaExchange) {
        return BindingBuilder.bind(filaResposta).to(vendaExchange).with(ROUTING_KEY_RESPOSTA);
    }

}
