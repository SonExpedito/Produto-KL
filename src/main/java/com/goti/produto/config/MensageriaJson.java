package com.goti.produto.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
public class MensageriaJson {
    private final ObjectMapper mapper = new ObjectMapper();
    private final RabbitTemplate rabbit;
    public MensageriaJson(RabbitTemplate rabbit) { this.rabbit = rabbit; }
    public <T> T ler(Message mensagem, Class<T> tipo) {
        try { return mapper.readValue(mensagem.getBody(), tipo); }
        catch (Exception e) { throw new IllegalArgumentException("Mensagem AMQP inválida",e); }
    }
    public void enviar(String rota, Object dados) {
        try {
            var msg = MessageBuilder.withBody(mapper.writeValueAsBytes(dados)).setContentType("application/json")
                .setDeliveryMode(MessageDeliveryMode.PERSISTENT).build();
            var confirmacao = new CorrelationData(UUID.randomUUID().toString());
            rabbit.send(RabbitMQConfig.VENDA_EXCHANGE, rota, msg, confirmacao);
            if (!confirmacao.getFuture().get(12, TimeUnit.SECONDS).ack() || confirmacao.getReturned() != null)
                throw new IllegalStateException("Mensagem não confirmada pelo RabbitMQ");
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new IllegalStateException("Publicação interrompida",e); }
        catch (Exception e) { throw new IllegalStateException("Falha na publicação RabbitMQ",e); }
    }
}
