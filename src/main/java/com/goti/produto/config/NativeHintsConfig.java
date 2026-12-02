package com.goti.produto.config;
import org.springframework.context.annotation.Configuration;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
@Configuration(proxyBeanMethods=false)
@RegisterReflectionForBinding({com.goti.produto.dto.NovaLiveDTO.class, com.goti.produto.dto.MensagensDTO.MensagemSolicitacaoDTO.class, com.goti.produto.dto.MensagensDTO.MensagemRespostaDTO.class, com.goti.produto.model.LiveStream.class})
public class NativeHintsConfig {}
