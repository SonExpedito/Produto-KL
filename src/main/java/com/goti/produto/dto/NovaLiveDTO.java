package com.goti.produto.dto;
import java.math.BigDecimal;
public record NovaLiveDTO(String titulo, String descricao, BigDecimal precoIngresso, Integer capacidadeMaxima, String categoria, String capaUrl) {}
