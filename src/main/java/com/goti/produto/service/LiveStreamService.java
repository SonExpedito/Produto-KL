package com.goti.produto.service;
import com.goti.produto.config.*;
import com.goti.produto.dto.MensagensDTO.*;
import com.goti.produto.model.*;
import com.goti.produto.repository.*;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.*;

@Service
public class LiveStreamService {
    private final LiveStreamRepository lives;
    private final ReservaProcessadaRepository reservas;
    private final MensageriaJson mensageria;
    private final TransactionTemplate transacao;
    public LiveStreamService(LiveStreamRepository lives, ReservaProcessadaRepository reservas, MensageriaJson mensageria, TransactionTemplate transacao) {
        this.lives=lives; this.reservas=reservas; this.mensageria=mensageria; this.transacao=transacao;
    }
    public LiveStream salvar(LiveStream live) { return lives.save(live); }
    public List<LiveStream> listarTodas() { return lives.findAll(); }
    public Optional<LiveStream> buscarPorId(String id) { return lives.findById(id); }
    @RabbitListener(queues=RabbitMQConfig.FILA_SOLICITACAO)
    public void processarValidacaoEstoqueVagas(Message mensagem) {
        var pedido=mensageria.ler(mensagem,MensagemSolicitacaoDTO.class);
        if(pedido.protocolo()==null || pedido.liveId()==null || pedido.quantidade()==null || pedido.quantidade()<1 || pedido.quantidade()>100) throw new IllegalArgumentException("Pedido inválido");
        var resposta=transacao.execute(status -> reservar(pedido));
        mensageria.enviar(RabbitMQConfig.ROUTING_KEY_RESPOSTA,resposta);
    }
    private MensagemRespostaDTO reservar(MensagemSolicitacaoDTO pedido) {
        var live=lives.bloquear(pedido.liveId());
        var anterior=reservas.findById(pedido.protocolo());
        if(anterior.isPresent()) return new MensagemRespostaDTO(pedido.protocolo(),anterior.get().isAprovado(),anterior.get().getMotivo());
        boolean aprovado=live.isPresent() && live.get().temVagas(pedido.quantidade());
        String motivo=aprovado ? "Vagas reservadas com sucesso!" : live.isEmpty() ? "Live não encontrada." : "Não há vagas suficientes.";
        if(aprovado) live.get().ocuparVagas(pedido.quantidade());
        reservas.saveAndFlush(new ReservaProcessada(pedido.protocolo(),aprovado,motivo));
        return new MensagemRespostaDTO(pedido.protocolo(),aprovado,motivo);
    }
}
