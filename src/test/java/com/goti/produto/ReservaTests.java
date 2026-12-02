package com.goti.produto;

import com.goti.produto.config.MensageriaJson;
import com.goti.produto.config.RabbitMQConfig;
import com.goti.produto.dto.MensagensDTO.*;
import com.goti.produto.model.LiveStream;
import com.goti.produto.service.LiveStreamService;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import java.math.BigDecimal;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class ReservaTests {
    @Autowired LiveStreamService lives;
    @MockitoBean MensageriaJson mensageria;

    @Test void reenvioNaoDuplicaReserva() {
        var live = lives.salvar(new LiveStream("Teste", "Descrição", BigDecimal.TEN, 2));
        var pedido = new MensagemSolicitacaoDTO(UUID.randomUUID().toString(), live.getId(), 1);
        Message mensagem = MessageBuilder.withBody(new byte[0]).build();
        when(mensageria.ler(mensagem, MensagemSolicitacaoDTO.class)).thenReturn(pedido);
        lives.processarValidacaoEstoqueVagas(mensagem);
        lives.processarValidacaoEstoqueVagas(mensagem);
        assertEquals(1, lives.buscarPorId(live.getId()).orElseThrow().getVagasOcupadas());
        verify(mensageria, times(2)).enviar(eq(RabbitMQConfig.ROUTING_KEY_RESPOSTA), eq(new MensagemRespostaDTO(pedido.protocolo(), true, "Vagas reservadas com sucesso!")));
    }
}
